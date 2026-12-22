<template>
  <div class="employee-page">
    <!-- 顶部搜索区域 -->
    <div class="search-bar">
      <el-input v-model="searchName" placeholder="请输入员工姓名" style="width: 240px" clearable />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <div class="right-btn">
        <el-button type="warning" @click="handleAdd">+ 添加员工</el-button>
      </div>
    </div>

    <!-- 员工表格  el表格的格式！！！！！！！-->
    <el-table
      :data="tableData"
      stripe
      border
      style="width: 100%; margin: 16px 0"
      empty-text="暂无员工数据"
    >
      <el-table-column label="员工姓名" prop="name" />
      <el-table-column label="账号" prop="account" />
      <el-table-column label="手机号" prop="phone" />
      <el-table-column label="账号状态" prop="status">
        <!-- 插槽！！！ -->
        <template #default="scope">
          <div style="display: flex; align-items: center; gap: 4px">
            <span
              :style="{
                width: '8px',
                height: '8px',
                borderRadius: '50%',
                background: scope.row.status === '1' ? '#67c23a' : '#f56c6c',
                flexShrink: 0,
                display: 'block',
              }"
            ></span>
            <span>{{ scope.row.status === '1' ? '启用' : '禁用' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="最后操作时间" prop="operateTime" />
      <el-table-column label="操作" width="160">
        <template #default="scope">
          <el-button link type="primary" @click="handleEdit(scope.row)">修改</el-button>
          <el-button link type="danger" @click="handleDisable(scope.row)">
            {{ scope.row.status === '1' ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页组件 -->
    <el-pagination
      v-model:current-page="pagination.currentPage"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { userList } from '@/api/employee'
import type { EmployeeRow } from '@/types'
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// 搜索框绑定
const searchName = ref('')

// ✅ 模拟初始数据，严格匹配 EmployeeRow（status 是字符串类型）
const mockEmployeeList: EmployeeRow[] = [
  {
    name: '张三',
    account: 'zhangsan',
    phone: '13800138001',
    status: '1',
    operateTime: '2026-10-25 10:20:30',
  },
  {
    name: '李四',
    account: 'lisi',
    phone: '13800138002',
    status: '0',
    operateTime: '2026-10-26 14:10:22',
  },
  {
    name: '王五',
    account: 'wangwu',
    phone: '13800138003',
    status: '1',
    operateTime: '2026-10-27 09:35:16',
  },
]

// 表格数据
const tableData = ref<EmployeeRow[]>([])
// 分页配置
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0,
})

// 查询
const handleSearch = () => {
  getList()
}

// 添加员工
const handleAdd = () => {
  console.log('打开新增员工弹窗')
}

// 修改
const handleEdit = (row: EmployeeRow) => {
  console.log('编辑员工：', row)
}

// 禁用/启用账号
const handleDisable = (row: EmployeeRow) => {
  console.log('切换状态', row)
}

// 每页条数改变
const handleSizeChange = (val: number) => {
  pagination.pageSize = val
  pagination.currentPage = 1
  getList()
}
// 页码切换
const handleCurrentChange = (val: number) => {
  pagination.currentPage = val
  getList()
}

// 请求员工列表（接口失败自动加载mock初始数据）
const getList = async () => {
  const param = {
    name: searchName.value,
    page: pagination.currentPage,
    pageSize: pagination.pageSize,
  }
  try {
    const res = await userList(param)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (err) {
    console.warn('接口请求失败，使用mock数据', err)
    tableData.value = mockEmployeeList
    pagination.total = mockEmployeeList.length
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}
.right-btn {
  margin-left: auto;
}
</style>
