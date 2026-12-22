<template>
  <div class="setmeal-container">
    <div class="header-row">
      <div class="search-bar">
        <el-input
          v-model="queryParams.name"
          placeholder="请填写套餐名称"
          clearable
          style="width: 220px"
        />
        <el-select
          v-model="queryParams.categoryId"
          placeholder="请选择分类"
          clearable
          style="width: 180px"
        >
          <el-option
            v-for="item in categoryList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
        <el-select
          v-model="queryParams.status"
          placeholder="请选择售卖状态"
          clearable
          style="width: 160px"
        >
          <el-option label="启售" :value="1" />
          <el-option label="停售" :value="0" />
        </el-select>
        <el-button type="primary" @click="getList">查询</el-button>
      </div>
      <div class="action-group">
        <el-button type="danger" link @click="batchDelete" v-if="selectedIds.length">
          批量删除
        </el-button>
        <el-button type="warning" @click="openDialog">+ 新建套餐</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      @selection-change="handleSelectionChange"
      stripe
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="name" label="套餐名称" />
      <el-table-column prop="image" label="图片">
        <template #default="{ row }">
          <el-image :src="row.image" fit="cover" style="width: 60px; height: 60px" />
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类名称" />
      <el-table-column prop="price" label="售价">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="status" label="售卖状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">
            {{ row.status === 1 ? '启售' : '停售' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="套餐描述" />
      <el-table-column label="操作" width="220" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          <el-button link :type="row.status === 1 ? 'info' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '停售' : '启售' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="page.pageNum"
        v-model:page-size="page.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @change="getList"
      />
    </div>

    <!-- 新增/修改套餐弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改套餐' : '新建套餐'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="套餐名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入套餐名称" />
        </el-form-item>
        <el-form-item label="套餐图片" prop="image">
          <el-upload
            class="avatar-uploader"
            action=""
            :auto-upload="false"
            :show-file-list="false"
            @change="handleUploadChange"
          >
            <img
              v-if="form.image"
              :src="form.image"
              style="width: 300px; height: 300px"
              class="avatar"
            />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option v-for="item in categoryList" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="套餐售价" prop="price">
          <el-input v-model="form.price" type="number" placeholder="套餐售价" />
        </el-form-item>
        <el-form-item label="套餐描述" prop="description">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="套餐描述" />
        </el-form-item>
        <el-form-item label="选择菜品" prop="dishIds">
          <el-select v-model="form.dishIds" multiple placeholder="选择套餐包含菜品">
            <el-option
              v-for="dish in dishList"
              :key="dish.id"
              :label="dish.name"
              :value="dish.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElForm } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { UploadRawFile } from 'element-plus'
// ========= 修复导入！分开引入，不再从setmeal里面拿分类菜品 =========
import {
  getSetmealPage,
  addSetmeal,
  getSetmealById,
  updateSetmeal,
  deleteSetmeal,
  setSetmealStatus,
} from '@/api/setmeal'
import { CategoryIds } from '@/api/category'
import { ADishList } from '@/api/dish'

// 类型定义
interface CategoryItem {
  id: number
  name: string
}
interface DishItem {
  id: number
  name: string
}
interface SetmealRow {
  id: number | null
  name: string
  image: string
  categoryId: number | null
  categoryName?: string
  price: string | number
  description: string
  status: 0 | 1
  dishIds: number[]
}

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<InstanceType<typeof ElForm> | null>(null)
const selectedIds = ref<number[]>([])

// 查询条件
const queryParams = reactive({
  name: '',
  categoryId: '',
  status: '',
})
const page = reactive({
  pageNum: 1,
  pageSize: 10,
})
const total = ref(0)
const tableData = ref<SetmealRow[]>([])

// 下拉选项数据
const categoryList = ref<CategoryItem[]>([])
const dishList = ref<DishItem[]>([])

// 表单
const form = reactive<SetmealRow>({
  id: null,
  name: '',
  image: '',
  categoryId: null,
  price: '',
  description: '',
  status: 1,
  dishIds: [],
})

// 校验规则
const rules = reactive({
  name: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  dishIds: [{ required: true, message: '请选择套餐菜品', trigger: 'change' }],
})

// 获取套餐列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getSetmealPage({
      page: page.pageNum,
      pageSize: page.pageSize,
      name: queryParams.name,
      categoryId: queryParams.categoryId,
      status: queryParams.status,
    })
    const pageData = res.data
    tableData.value = pageData.records
    total.value = pageData.total
  } catch (err) {
    ElMessage.error('查询套餐列表失败')
    console.error(err)
  } finally {
    loading.value = false
  }
}

// 加载分类（调用category.ts的pagequery）
const getCategoryList = async () => {
  try {
    const res = await CategoryIds()
    categoryList.value = res.data || []
    console.log(categoryList.value + '你好你好')
  } catch (err) {
    ElMessage.error('加载分类失败')
    console.error(err)
  }
}
// 加载菜品（调用dish.ts的dishList）
const getDishList = async () => {
  try {
    const res = await ADishList({ page: 1, pageSize: 1000 })
    dishList.value = res.data.records || []
  } catch (err) {
    ElMessage.error('加载菜品失败')
    console.error(err)
  }
}

// 图片上传回调（仅本地预览，提交前需要换成后端上传接口返回地址）
const handleUploadChange = (file: UploadRawFile) => {
  form.image = URL.createObjectURL(file.raw)
}

// 打开弹窗
const openDialog = async (row?: SetmealRow) => {
  await Promise.all([getCategoryList(), getDishList()])

  formRef.value?.resetFields()
  if (row) {
    isEdit.value = true
    try {
      const res = await getSetmealById(row.id!)
      Object.assign(form, res.data)
      form.dishIds = (res.data.dishIds || []).map(Number)
    } catch (err) {
      ElMessage.error('获取套餐详情失败')
      console.error(err)
      return
    }
  } else {
    isEdit.value = false
    form.id = null
    form.name = ''
    form.image = ''
    form.categoryId = null
    form.price = ''
    form.description = ''
    form.dishIds = []
  }
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  await formRef.value?.validate(async (valid: boolean) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateSetmeal(form)
      } else {
        await addSetmeal(form)
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      getList()
    } catch (err) {
      ElMessage.error('保存套餐失败')
      console.error(err)
    }
  })
}

// 删除单条
const handleDelete = (row: SetmealRow) => {
  ElMessageBox.confirm('确定删除该套餐？')
    .then(async () => {
      try {
        await deleteSetmeal([row.id!])
        ElMessage.success('删除成功')
        getList()
      } catch (err) {
        ElMessage.error('删除失败')
        console.error(err)
      }
    })
    .catch(() => {})
}

// 批量删除
const batchDelete = () => {
  ElMessageBox.confirm(`确定批量删除${selectedIds.value.length}条套餐？`)
    .then(async () => {
      try {
        await deleteSetmeal(selectedIds.value)
        ElMessage.success('批量删除成功')
        selectedIds.value = []
        getList()
      } catch (err) {
        ElMessage.error('批量删除失败')
        console.error(err)
      }
    })
    .catch(() => {})
}

// 多选收集id
const handleSelectionChange = (val: SetmealRow[]) => {
  selectedIds.value = val.map((item) => item.id!)
}

// 启售停售切换
const toggleStatus = async (row: SetmealRow) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await setSetmealStatus(newStatus, [row.id!])
    ElMessage.success('状态切换成功')
    getList()
  } catch (err) {
    ElMessage.error('状态修改失败')
    console.error(err)
  }
}

onMounted(() => {
  getList()
  getCategoryList()
  getDishList()
})
</script>

<style scoped>
.setmeal-container {
  padding: 16px;
}
.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  object-fit: cover;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #dcdcdc;
  border-radius: 6px;
}
</style>
