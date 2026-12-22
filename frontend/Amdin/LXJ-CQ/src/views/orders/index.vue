<template>
  <!-- 订单标签栏 -->
  <el-tabs v-model="activeStatus" @tab-change="handleTabChange">
    <el-tab-pane label="全部订单" name="all" />
    <el-tab-pane label="待接单" name="WAIT_ACCEPT">
      <template #label>
        <span>待接单</span>
        <el-badge v-if="waitOrderCount > 0" :value="waitOrderCount" class="ml-2" />
      </template>
    </el-tab-pane>
    <el-tab-pane label="待派送" name="WAIT_DELIVER">
      <template #label>
        <span>待派送</span>
        <el-badge v-if="waitDeliverCount > 0" :value="waitDeliverCount" class="ml-2" />
      </template>
    </el-tab-pane>
    <el-tab-pane label="派送中" name="DELIVERING">
      <template #label>
        <span>派送中</span>
        <el-badge
          v-if="deliveryInProgressCount > 0"
          :value="deliveryInProgressCount"
          class="ml-2"
        />
      </template>
    </el-tab-pane>
    <el-tab-pane label="已完成" name="COMPLETED" />
    <el-tab-pane label="已取消" name="CANCELLED" />
  </el-tabs>

  <!-- 搜索表单 -->
  <el-form :inline="true" class="search-form mt-4">
    <el-form-item label="订单号">
      <el-input v-model="searchForm.orderNo" placeholder="请填写订单号" />
    </el-form-item>
    <el-form-item label="手机号">
      <el-input v-model="searchForm.phone" placeholder="请填写手机号" />
    </el-form-item>
    <el-form-item label="下单时间">
      <el-date-picker
        v-model="searchForm.orderTimeRange"
        type="daterange"
        range-separator="-"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
      />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="tableRequest">查询</el-button>
    </el-form-item>
  </el-form>

  <!-- ✅ 卡片网格区域 -->
  <div class="card-wrap mt-4">
    <el-row :gutter="20">
      <el-col :span="8" v-for="row in tableData" :key="row.number">
        <el-card class="order-card" shadow="hover">
          <!-- 卡片头部：订单号 + 时间 -->
          <div class="card-head">
            <div class="order-id">Order #{{ row.number }}</div>
            <div class="order-time">{{ row.estimatedDeliveryTime }}</div>
          </div>

          <!-- 菜品区域 -->
          <div class="goods-list">
            <div class="goods-item" v-if="row.orderDishes">
              <div class="goods-info">
                <div class="goods-name">{{ row.orderDishes }}</div>
                <div class="goods-desc">收货地址：{{ row.address }}</div>
              </div>
              <div class="goods-price">¥{{ row.amount }}</div>
            </div>
          </div>

          <!-- 底部：合计金额 + 操作按钮 -->
          <div class="card-footer">
            <div class="total-price">¥{{ row.amount }}</div>
            <div class="btn-group">
              <!-- 待接单：接单 + 拒单 -->
              <template v-if="row.status === 2">
                <el-button size="small" plain type="danger" @click="openRejectDialog(row)"
                  >拒单</el-button
                >
                <el-button size="small" plain type="success" @click="order(row)">接单</el-button>
              </template>
              <!-- 可取消订单：点击打开弹窗 -->
              <template v-else-if="row.status === 3">
                <el-button size="small" plain type="danger" @click="openCancelDialog(row)"
                  >取消</el-button
                >
              </template>
              <!-- 已取消 -->
              <el-tag v-else-if="row.status === 6" size="small" type="info">已取消</el-tag>
              <!-- 待派送 tag 修复：status=3 -->
              <el-tag v-else-if="row.status === 3" size="small" type="primary">待派送</el-tag>
              <!-- 查看按钮 全部都有 -->
              <el-button size="small" text type="primary" @click="checkOut(row)">查看</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空数据提示 -->
    <el-empty v-if="tableData.length === 0" description="暂无订单" />
  </div>

  <!-- 分页 -->
  <el-pagination
    v-model:current-page="pageInfo.pageNum"
    v-model:page-size="pageInfo.pageSize"
    :total="pageInfo.total"
    :page-sizes="[12, 24, 48, 60]"
    layout="total, sizes, prev, pager, next, jumper"
    background
    class="mt-4"
    @change="tableRequest"
  />

  <!-- 详情弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    title="订单详情"
    width="600px"
    destroy-on-close
    :close-on-click-modal="false"
    @open="handleOpen"
    @close="handleClose"
  >
    <el-form :model="detailForm" label-width="110px">
      <el-form-item label="订单号">
        <span>{{ detailForm.orderNo || '-' }}</span>
      </el-form-item>
      <el-form-item label="订单菜品">
        <span>{{ detailForm.goodsName || '-' }}</span>
      </el-form-item>
      <el-form-item label="地址">
        <span>{{ detailForm.address || '-' }}</span>
      </el-form-item>
      <el-form-item label="预计送达时间">
        <span>{{ detailForm.estimateTime || '-' }}</span>
      </el-form-item>
      <el-form-item label="实收金额">
        <span>¥{{ detailForm.payAmount || 0 }}</span>
      </el-form-item>
      <el-form-item label="备注">
        <span>{{ detailForm.remark || '无' }}</span>
      </el-form-item>
      <el-form-item label="餐具数量">
        <span>{{ detailForm.tablewareNum || 0 }}</span>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 取消订单弹窗 -->
  <el-dialog
    v-model="cancelDialogVisible"
    title="取消订单"
    width="440px"
    :close-on-click-modal="false"
  >
    <el-form :model="cancelForm" label-width="85px">
      <el-form-item label="取消原因" required>
        <el-input
          v-model="cancelForm.cancelReason"
          type="textarea"
          :rows="4"
          placeholder="请输入取消原因"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="cancelDialogVisible = false">取消</el-button>
      <el-button type="danger" @click="submitCancel">确认取消</el-button>
    </template>
  </el-dialog>

  <!-- 拒单弹窗 -->
  <el-dialog v-model="rejectDialogVisible" title="拒单" width="440px" :close-on-click-modal="false">
    <el-form :model="rejectForm" label-width="85px">
      <el-form-item label="拒单原因" required>
        <el-input
          v-model="rejectForm.rejectReason"
          type="textarea"
          :rows="4"
          placeholder="请输入拒单原因"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="rejectDialogVisible = false">取消</el-button>
      <el-button type="danger" @click="submitReject">确认拒单</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { cancelOrder, handleOrder, orderList, statistics } from '@/api/order'
import type { OrderRow } from '@/types'
import type { RequestModelType } from '@/types/orders'
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

const searchForm = ref({
  orderNo: null,
  phone: null,
  orderTimeRange: [] as string[] | undefined,
})
const tableData = ref<OrderRow[]>([])

const activeStatus = ref<string>('all')

// 分页参数
const pageInfo = ref({
  pageNum: 1,
  pageSize: 12,
  total: 0,
})

// 弹窗详情数据
const detailForm = ref({
  orderNo: '',
  goodsName: '',
  address: '',
  estimateTime: '',
  payAmount: '',
  remark: '',
  tablewareNum: 0,
})

// ✅ 和后端 VO 字段一一对应
const waitOrderCount = ref<number>(0)
const waitDeliverCount = ref<number>(0)
const deliveryInProgressCount = ref<number>(0)

// 请求模板
const requestModel: RequestModelType = {
  page: 1,
  pageSize: 10,
  number: null,
  phone: null,
  status: null,
  beginTime: null,
  endTime: null,
}

// tab切换事件
const handleTabChange = (tabName: string) => {
  console.log('切换标签：', tabName)
  pageInfo.value.pageNum = 1
  if (tabName === 'WAIT_ACCEPT') {
    requestModel.status = 2
  } else if (tabName === 'WAIT_DELIVER') {
    requestModel.status = 3
  } else if (tabName === 'DELIVERING') {
    requestModel.status = 4
  } else if (tabName === 'COMPLETED') {
    requestModel.status = 5
  } else if (tabName === 'CANCELLED') {
    requestModel.status = 6
  } else {
    requestModel.status = null
  }
  tableRequest()
}

// 获取订单列表
const tableRequest = async () => {
  requestModel.page = pageInfo.value.pageNum
  requestModel.pageSize = pageInfo.value.pageSize
  requestModel.number = searchForm.value.orderNo
  requestModel.phone = searchForm.value.phone

  if (searchForm.value.orderTimeRange && searchForm.value.orderTimeRange.length === 2) {
    requestModel.beginTime = searchForm.value.orderTimeRange[0]
    requestModel.endTime = searchForm.value.orderTimeRange[1]
  } else {
    requestModel.beginTime = null
    requestModel.endTime = null
  }

  const res = await orderList(requestModel)
  if (res.code === 1) {
    tableData.value = res.data.records
    pageInfo.value.total = res.data.total
  }
}

// ✅ 读取后端 statics 返回的 VO
const loadStatistics = async () => {
  const res = await statistics()

  console.log(res, '我的订单状态')
  if (res.code === 1) {
    waitOrderCount.value = res.data.waitOrder ?? 0
    waitDeliverCount.value = res.data.waitDeliver ?? 0
    deliveryInProgressCount.value = res.data.deliveryInProgress ?? 0
  }
}

// 刷新：列表 + 统计角标
const refreshAll = async () => {
  await tableRequest()
  await loadStatistics()
}

onMounted(async () => {
  await refreshAll()
})

const dialogVisible = ref(false)

const handleOpen = () => {
  console.log('弹窗打开')
}
const handleClose = () => {
  detailForm.value = {
    orderNo: '',
    goodsName: '',
    address: '',
    estimateTime: '',
    payAmount: '',
    remark: '',
    tablewareNum: 0,
  }
}
const onSubmit = () => {
  dialogVisible.value = false
}

// 接单
const order = async (row: OrderRow) => {
  const res = await handleOrder({
    id: row.number,
    status: 3,
  })
  if (res.code === 1) {
    ElMessage.success('接单成功')
    await refreshAll()
  }
}

// ========== 拒单弹窗逻辑 ==========
const rejectDialogVisible = ref(false)
const currentRejectRow = ref<OrderRow | null>(null)
const rejectForm = ref({
  rejectReason: '',
})
const openRejectDialog = (row: OrderRow) => {
  currentRejectRow.value = row
  rejectForm.value.rejectReason = ''
  rejectDialogVisible.value = true
}
const submitReject = async () => {
  if (!rejectForm.value.rejectReason.trim()) {
    ElMessage.warning('请输入拒单原因')
    return
  }
  if (!currentRejectRow.value) return

  const res = await cancelOrder({
    id: currentRejectRow.value.number,
    cancelReason: rejectForm.value.rejectReason,
  })
  if (res.code === 1) {
    rejectDialogVisible.value = false
    ElMessage.success('拒单成功')
    await refreshAll()
  }
}

// ========== 取消订单弹窗逻辑 ==========
const cancelDialogVisible = ref(false)
const currentCancelRow = ref<OrderRow | null>(null)
const cancelForm = ref({
  cancelReason: '',
})
const openCancelDialog = (row: OrderRow) => {
  currentCancelRow.value = row
  cancelForm.value.cancelReason = ''
  cancelDialogVisible.value = true
}
const submitCancel = async () => {
  if (!cancelForm.value.cancelReason.trim()) {
    ElMessage.warning('请输入取消原因')
    return
  }
  if (!currentCancelRow.value) return

  const res = await cancelOrder({
    id: currentCancelRow.value.number,
    cancelReason: cancelForm.value.cancelReason,
  })
  if (res.code === 1) {
    cancelDialogVisible.value = false
    ElMessage.success('订单取消成功')
    await refreshAll()
  }
}

// 查看
const checkOut = (row: OrderRow) => {
  dialogVisible.value = true
  detailForm.value.orderNo = row.number
  detailForm.value.payAmount = row.amount
  detailForm.value.remark = row.remark || '无'
  detailForm.value.address = row.address
  detailForm.value.goodsName = row.orderDishes
  detailForm.value.estimateTime = row.estimatedDeliveryTime
  detailForm.value.tablewareNum = row.tablewareNumber
}
</script>

<style scoped>
.order-card {
  border-radius: 12px;
}
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}
.order-id {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}
.order-time {
  color: #999;
  font-size: 13px;
}
.goods-list {
  margin-bottom: 16px;
}
.goods-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}
.goods-name {
  font-weight: 500;
  color: #333;
}
.goods-desc {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
.goods-price {
  color: #333;
  font-weight: 500;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #eee;
}
.total-price {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}
.btn-group {
  display: flex;
  gap: 6px;
}
</style>
