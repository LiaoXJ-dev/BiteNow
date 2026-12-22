<template>
  <el-card>
    <!-- 搜索区域 -->
    <div
      class="search-area"
      style="margin-bottom: 16px; display: flex; align-items: center; gap: 12px"
    >
      <span>分类名称：</span>
      <el-input
        v-model="queryParams.name"
        placeholder="请填写分类名称"
        style="width: 240px"
        clearable
      />
      <span>分类类型：</span>
      <el-select
        v-model="queryParams.type"
        placeholder="暂未支持后端筛选"
        style="width: 200px"
        clearable
        disabled
      >
        <el-option label="菜品分类" :value="1" />
        <el-option label="套餐分类" :value="2" />
      </el-select>
      <el-button type="primary" @click="getCategoryList">查询</el-button>

      <div style="margin-left: auto">
        <el-button type="primary" @click="openAddDialog(1)">+新增菜品分类</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="tableLoading">
      <el-table-column label="分类图片">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="row.image"
            style="width: 60px; height: 60px"
            fit="cover"
            preview
          />
          <span v-else style="color: #999">无图</span>
        </template>
      </el-table-column>
      <el-table-column label="分类名称" prop="name" />
      <el-table-column label="分类类型">
        <template #default="{ row }">
          {{ row.type === 1 ? '菜品分类' : row.type === 2 ? '套餐分类' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="排序" prop="sort" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <span :style="row.status === 1 ? 'color:green' : 'color:red'">
            {{ row.status === 1 ? '● 启用' : '● 禁用' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作时间" prop="updateTime" />
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="handleEdit(row)">修改</el-button>
          <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          <el-button link type="warning" size="small" @click="handleStatus(row)" :disabled="true">
            {{ row.status === 1 ? '禁用' : '启用' }}（后端未实现）
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      style="margin-top: 16px; text-align: right"
      :current-page="queryParams.pageNum"
      :page-size="queryParams.pageSize"
      :total="total"
      layout="total,prev,pager,next,jumper"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
    />
  </el-card>

  <!-- 新增&修改弹窗 -->
  <el-dialog v-model="dialogVisible" :title="form.id ? '修改分类' : '新增分类'" width="520px">
    <el-form ref="formRef" :model="form" label-width="80px" :rules="rules">
      <el-form-item label="分类名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="分类类型" prop="type">
        <el-select v-model="form.type">
          <el-option label="菜品分类" :value="1" />
          <el-option label="套餐分类" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
      <el-form-item label="分类图片" prop="image">
        <div class="upload-row">
          <div v-if="previewImg" class="img-preview">
            <img :src="previewImg" />
          </div>
          <div v-else class="img-empty">暂无图片</div>
          <el-button type="primary" @click="triggerFile">选择图片</el-button>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display: none"
            @change="onFileSelect"
          />
          <el-button v-if="previewImg" type="danger" link @click="clearImage">移除</el-button>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
    </template>
  </el-dialog>

  <custom :visible="falg" @confirm="confirm" @close="close"></custom>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Custom from './custom.vue'
import { CategoryList, addCategory, updateCategory, delCategory } from '@/api/category.ts'
// 重点：引入上传方法，和dish共用
import { uploadImage } from '@/api/dish'

const falg = ref(false)
const confirm = () => {
  console.log('关闭')
  falg.value = false
}
const close = () => {
  console.log('关闭')
  falg.value = false
}

const queryParams = ref({
  name: '',
  type: null,
  pageNum: 1,
  pageSize: 10,
})
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const tableLoading = ref(false)
const submitLoading = ref(false)

// 上传相关变量（和dish页面保持一致）
const fileInput = ref(null)
const previewImg = ref('')
const rawFile = ref(null)

const form = ref({
  id: null,
  name: '',
  type: 1,
  sort: 0,
  image: '',
  status: 1,
})

// 表单校验规则：图片使用自定义校验，和dish一样
const rules = ref({
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择分类类型', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'blur' }],
  image: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: (_rule, _value, callback) => {
        if (form.value.image || rawFile.value) {
          callback()
        } else {
          callback(new Error('请上传分类图片'))
        }
      },
    },
  ],
})

// 获取列表
const getCategoryList = async () => {
  tableLoading.value = true
  // 传给后端只支持 name / pageNum / pageSize，剔除 type
  const sendParams = {
    name: queryParams.value.name,
    pageNum: queryParams.value.pageNum,
    pageSize: queryParams.value.pageSize,
  }
  try {
    const res = await CategoryList(sendParams)
    if (res.code === 1) {
      tableData.value = res.data.records
      total.value = res.data.total
    } else {
      ElMessage.error(res.msg || '获取列表失败')
    }
  } catch (err) {
    ElMessage.error('网络异常')
  } finally {
    tableLoading.value = false
  }
}

// 分页
const handleCurrentChange = (page) => {
  queryParams.value.pageNum = page
  getCategoryList()
}
const handleSizeChange = (size) => {
  queryParams.value.pageSize = size
  queryParams.value.pageNum = 1
  getCategoryList()
}

// 打开新增弹窗
const openAddDialog = (type) => {
  dialogVisible.value = true
  form.value = { id: null, name: '', type, sort: 0, image: '', status: 1 }
  // 清空图片预览和文件
  clearImage()
  formRef.value?.clearValidate()
}

// 打开修改弹窗
const handleEdit = (row) => {
  dialogVisible.value = true
  form.value = { ...row }
  rawFile.value = null
  previewImg.value = row.image || ''
  formRef.value?.clearValidate()
}

// ========= 图片上传相关方法（复制dish逻辑） =========
const triggerFile = () => fileInput.value?.click()

const onFileSelect = (e) => {
  const target = e.target
  if (!target.files?.length) return
  const file = target.files[0]

  // 限制图片大小 2MB
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 2MB')
    target.value = ''
    return
  }

  rawFile.value = file
  previewImg.value = URL.createObjectURL(file)
  formRef.value?.validateField('image')
  target.value = ''
}

const clearImage = () => {
  if (previewImg.value) {
    URL.revokeObjectURL(previewImg.value)
  }
  previewImg.value = ''
  rawFile.value = null
  form.value.image = ''
  if (fileInput.value) fileInput.value.value = ''
  formRef.value?.validateField('image')
}
// =====================================================

// 提交新增/编辑
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      // 如果选了新文件，先上传图片
      if (rawFile.value) {
        try {
          const res = await uploadImage(rawFile.value)
          form.value.image = res
        } catch (uploadErr) {
          ElMessage.error('图片上传失败，请重新选择图片')
          console.log(uploadErr)
          submitLoading.value = false
          return
        }
      }

      if (!form.value.image) {
        ElMessage.warning('图片不能为空')
        submitLoading.value = false
        return
      }

      let res
      if (form.value.id) {
        res = await updateCategory(form.value)
      } else {
        res = await addCategory(form.value)
      }
      if (res.code === 1) {
        ElMessage.success(form.value.id ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getCategoryList()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (err) {
      ElMessage.error('提交失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 删除（带确认弹窗）
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除【${row.name}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const res = await delCategory(row.id)
    if (res.code === 1) {
      ElMessage.success('删除成功')
      getCategoryList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch {
    // 用户点取消，不提示
  }
}

// 切换启用禁用：后端暂无接口
const handleStatus = () => {
  ElMessage.warning('请后端先实现 changeStatus 接口！')
}

onMounted(() => {
  getCategoryList()
})
</script>

<style scoped>
.search-area {
  flex-wrap: wrap;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 14px;
}
.img-preview,
.img-empty {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #eee;
}
.img-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.img-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  border-style: dashed;
}
</style>
