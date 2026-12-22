<template>
  <div class="dish-page">
    <!-- 查询区域 -->
    <div class="search-bar">
      <el-input
        v-model="searchParams.name"
        placeholder="请填写菜品名称"
        style="width: 220px"
        clearable
      />
      <el-input
        v-model="searchParams.name"
        placeholder="请填写菜品名称"
        style="width: 220px"
        clearable
      />
      <el-select
        v-model="searchParams.categoryId"
        placeholder="请选择分类"
        style="width: 180px"
        clearable
      >
        <el-option label="蜀味烤" :value="1" />
        <el-option label="汤类" :value="2" />
        <el-option label="蜀味牛蛙" :value="3" />
        <el-option label="分类4" :value="4" />
        <el-option label="分类5" :value="5" />
        <el-option label="分类7" :value="7" />
      </el-select>

      <el-select
        v-model="searchParams.status"
        placeholder="请选择状态"
        style="width: 180px"
        clearable
      >
        <el-option label="启售" :value="1" />
        <el-option label="停售" :value="0" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>

      <div class="action-group">
        <el-button type="danger" text :loading="deleteLoading" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="warning" @click="handleAdd">+ 新建菜品</el-button>
      </div>
    </div>

    <!-- 菜品表格 -->
    <el-table
      :data="tableData"
      ref="tableRef"
      border
      @selection-change="handleSelectionChange"
      empty-text="暂无菜品数据"
      row-key="id"
      class="dish-table"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="菜品名称" prop="name" min-width="130" />

      <el-table-column label="图片" width="90">
        <template #default="scope">
          <el-image
            v-if="scope.row.image"
            :src="scope.row.image"
            style="width: 46px; height: 46px; border-radius: 6px"
            fit="cover"
            :preview-src-list="[scope.row.image]"
          />
          <span v-else class="no-img">无图</span>
        </template>
      </el-table-column>

      <el-table-column label="分类ID" prop="categoryId" width="100" />

      <el-table-column label="售价" width="110">
        <template #default="scope">
          <span class="price-text">¥{{ Number(scope.row.price).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="售卖状态" width="110">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 1 ? '启售' : '停售' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="菜品描述" prop="description" show-overflow-tooltip min-width="160" />
      <el-table-column label="操作" width="240">
        <template #default="scope">
          <el-button type="primary" link size="small" @click="handleEdit(scope.row)"
            >修改</el-button
          >
          <el-button
            type="danger"
            link
            size="small"
            :loading="deleteLoading"
            @click="handleDelete(scope.row)"
            >删除</el-button
          >
          <el-button
            type="primary"
            link
            size="small"
            :loading="statusLoading"
            @click="handleChangeStatus(scope.row)"
          >
            {{ scope.row.status === 1 ? '停售' : '启售' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="searchParams.page"
        v-model:page-size="searchParams.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getDishList"
        @current-change="getDishList"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="addDialogVisible"
      :title="editId ? '编辑菜品' : '新增菜品'"
      width="540px"
      @close="onDialogClose"
      class="common-dialog"
    >
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="100px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="addForm.categoryId" placeholder="请选择分类">
            <el-option label="蜀味烤" :value="1" />
            <el-option label="汤类" :value="2" />
            <el-option label="蜀味牛蛙" :value="3" />
            <el-option label="分类4" :value="4" />
            <el-option label="分类5" :value="5" />
            <el-option label="分类7" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input-number
            v-model="addForm.price"
            :min="0"
            :precision="2"
            placeholder="请输入售价"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="菜品图片" prop="image">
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

        <el-form-item label="售卖状态" prop="status">
          <el-radio-group v-model="addForm.status">
            <el-radio :value="1">启售</el-radio>
            <el-radio :value="0">停售</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜品描述" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入菜品描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAddForm">确认</el-button>
      </template>
    </el-dialog>

    <!-- ==========【自定义删除确认弹窗｜柔和遮罩】 ========== -->
    <el-dialog
      v-model="delDialogVisible"
      width="420px"
      :close-on-click-modal="false"
      class="del-confirm-dialog"
    >
      <div class="del-content">
        <el-icon class="warn-icon" size="44"><WarningFilled /></el-icon>
        <div class="del-text">
          <div class="del-title">确认删除</div>
          <div class="del-desc">{{ delTipText }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="delDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="deleteLoading" @click="confirmDeleteAction"
          >确认删除</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import type { TableInstance, FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { WarningFilled } from '@element-plus/icons-vue'
import { ADishList, ADishAdd, ADishUpdate, ADishDelete, uploadImage } from '@/api/dish'
import type { DishItem, DishSearchParams, ApiResult, PageResult } from '@/types'

defineOptions({ name: 'DishPage' })

const searchParams = reactive<DishSearchParams>({
  page: 1,
  pageSize: 10,
  name: null,
  categoryId: null,
  status: null,
})

const tableRef = ref<TableInstance>()
const tableData = ref<DishItem[]>([])
const selectedRows = ref<DishItem[]>([])
const pagination = reactive({ total: 0 })

const addDialogVisible = ref(false)
const addFormRef = ref<FormInstance>()
const fileInput = ref<HTMLInputElement | null>(null)
const previewImg = ref('')
const rawFile = ref<File | null>(null)
const editId = ref<number | null>(null)
const submitLoading = ref(false)
const deleteLoading = ref(false)
const statusLoading = ref(false)

// 删除弹窗
const delDialogVisible = ref(false)
const delTipText = ref('')
let pendingDeleteIds: number[] = []

const addForm = ref<Partial<DishItem>>({
  name: '',
  categoryId: undefined,
  price: 0,
  image: '',
  status: 1,
  description: '',
})

const addFormRules: FormRules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  image: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: (_rule, _value, callback) => {
        if (addForm.value.image || rawFile.value) {
          callback()
        } else {
          callback(new Error('请上传菜品图片'))
        }
      },
    },
  ],
  status: [{ required: true, message: '请选择售卖状态', trigger: 'change' }],
}

const triggerFile = () => fileInput.value?.click()

const onFileSelect = (e: Event) => {
  const target = e.target as HTMLInputElement
  if (!target.files?.length) return
  const file = target.files[0]!

  // 限制图片大小 2MB
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 2MB')
    target.value = ''
    return
  }

  rawFile.value = file
  previewImg.value = URL.createObjectURL(file)
  addFormRef.value?.validateField('image')

  // 清空 value，允许重复选择同一张图片
  target.value = ''
}

const clearImage = () => {
  if (previewImg.value) {
    URL.revokeObjectURL(previewImg.value)
  }
  previewImg.value = ''
  rawFile.value = null
  addForm.value.image = ''
  if (fileInput.value) fileInput.value.value = ''
  addFormRef.value?.validateField('image')
}

const resetForm = () => {
  addFormRef.value?.resetFields()
  clearImage()
  addForm.value = {
    name: '',
    categoryId: undefined,
    price: 0,
    image: '',
    status: 1,
    description: '',
  }
}
const handleAdd = () => {
  editId.value = null
  resetForm()
  addDialogVisible.value = true
}
const handleEdit = (row: DishItem) => {
  editId.value = row.id ?? null
  addForm.value = { ...row }
  rawFile.value = null
  previewImg.value = row.image || ''
  addDialogVisible.value = true
}
const onDialogClose = () => {
  resetForm()
  addFormRef.value?.clearValidate()
}

const submitAddForm = async () => {
  if (!addFormRef.value) return
  submitLoading.value = true
  try {
    await addFormRef.value.validate()

    // 如果有待上传文件
    if (rawFile.value) {
      try {
        const res = await uploadImage(rawFile.value)
        // 你的拦截器已经把 data 剥出来，res 直接就是图片链接
        addForm.value.image = res
      } catch (uploadErr) {
        ElMessage.error('图片上传失败，请重新选择图片')
        console.log(uploadErr)
        submitLoading.value = false
        return
      }
    }

    if (!addForm.value.image) {
      console.log('图片不能为空')
      ElMessage.warning('图片不能为空')
      submitLoading.value = false
      return
    }

    if (editId.value === null) {
      await ADishAdd(addForm.value)
      ElMessage.success('新增菜品成功')
    } else {
      await ADishUpdate({ id: editId.value, ...addForm.value })
      ElMessage.success('修改菜品成功')
    }
    addDialogVisible.value = false

    getDishList()
  } catch (err) {
    const msg = err instanceof Error ? err.message : '请求失败'
    ElMessage.error(msg)
    console.error(err)
  } finally {
    submitLoading.value = false
  }
}

const onSearch = () => {
  searchParams.page = 1
  getDishList()
}
const getDishList = async () => {
  try {
    const res = (await ADishList(searchParams)) as ApiResult<PageResult<DishItem>>
    if (res.code === 1) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    } else throw new Error(res.msg || '接口返回失败')
  } catch (err) {
    ElMessage.error(err instanceof Error ? err.message : '加载菜品失败')
    tableData.value = []
    pagination.total = 0
  }
}
const handleSelectionChange = (rows: DishItem[]) => (selectedRows.value = rows)

// 打开删除弹窗 - 单条
const handleDelete = (row: DishItem) => {
  if (!row.id) return
  pendingDeleteIds = [row.id]
  delTipText.value = `确定删除菜品【${row.name}】？删除之后不可恢复！`
  delDialogVisible.value = true
}
// 打开删除弹窗 - 批量
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) return ElMessage.warning('请勾选要删除的数据')
  pendingDeleteIds = selectedRows.value.map((i) => i.id!).filter(Boolean)
  delTipText.value = `确定批量删除选中 ${pendingDeleteIds.length} 个菜品？删除后不可恢复！`
  delDialogVisible.value = true
}

// 真正执行删除
const confirmDeleteAction = async () => {
  deleteLoading.value = true
  try {
    for (const id of pendingDeleteIds) await ADishDelete(id)
    ElMessage.success('删除成功')
    delDialogVisible.value = false
    await reloadAfterDelete()
  } catch (err) {
    ElMessage.error('删除失败，请重试')
    console.error(err)
  } finally {
    deleteLoading.value = false
  }
}

async function reloadAfterDelete() {
  await getDishList()
  if (tableData.value.length === 0 && searchParams.page > 1) {
    searchParams.page -= 1
    await getDishList()
  }
  tableRef.value?.clearSelection()
  selectedRows.value = []
}

const handleChangeStatus = async (row: DishItem) => {
  if (!row.id) return
  const nextStatus = row.status === 1 ? 0 : 1
  const text = nextStatus === 1 ? '启售' : '停售'
  try {
    statusLoading.value = true
    await ADishUpdate({ id: row.id, status: nextStatus })
    ElMessage.success(`已${text}`)
    getDishList()
  } catch {
    ElMessage.error(`${text}失败，请重试`)
  } finally {
    statusLoading.value = false
  }
}

getDishList()
</script>

<style scoped>
.dish-page {
  padding: 16px;
  background: #f7f8fa;
  min-height: calc(100vh - 20px);
}
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 14px;
}
.action-group {
  margin-left: auto;
  display: flex;
  gap: 12px;
}
.dish-table {
  background: #fff;
  border-radius: 8px;
}
.no-img {
  color: #999;
  font-size: 13px;
}
.price-text {
  color: #e64340;
  font-weight: 500;
}
.pagination-wrap {
  margin-top: 18px;
  display: flex;
  justify-content: center;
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

/* 删除弹窗样式 */
:deep(.del-confirm-dialog .el-overlay) {
  background-color: rgba(0, 0, 0, 0.38) !important;
}
:deep(.del-confirm-dialog .el-dialog) {
  border-radius: 12px;
}
.del-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 4px;
}
.warn-icon {
  color: #e6a23c;
}
.del-title {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}
.del-desc {
  color: #666;
  font-size: 14px;
}
</style>
