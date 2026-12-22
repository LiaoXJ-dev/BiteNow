<template>
  <div class="dashboard-wrap">
    <!-- 欢迎头部 -->
    <div class="welcome-card">
      <div class="welcome-left">
        <h2>{{ greetText }}，张三 ☀️</h2>
        <p>实时查看营业和订单数据，及时处理新订单</p>
      </div>
      <div class="welcome-right">
        <el-tag type="success" size="large">营业中</el-tag>
      </div>
    </div>

    <!-- 指标卡片组 -->
    <div class="stat-row">
      <div class="stat-card blue">
        <div class="stat-title">今日订单</div>
        <div class="stat-num">{{ stat.todayOrder }}</div>
        <div class="stat-desc">
          待接单：{{ stat.waitAccept }}｜待派送：{{ stat.waitSend }}｜已完成：{{
            stat.finish
          }}｜已取消：{{ stat.cancel }}
        </div>
      </div>
      <div class="stat-card orange">
        <div class="stat-title">今日营收</div>
        <div class="stat-num">¥{{ stat.income }}</div>
        <div class="stat-desc">不含优惠：¥{{ stat.originIncome }}</div>
      </div>
      <div class="stat-card purple">
        <div class="stat-title">今日访客</div>
        <div class="stat-num">{{ stat.visitor }}</div>
        <div class="stat-desc">下单转化率：{{ stat.rate }}%</div>
      </div>
      <div class="stat-card green">
        <div class="stat-title">菜品销量</div>
        <div class="stat-num">{{ stat.saleDish }}</div>
        <div class="stat-desc">今日已售出份数</div>
      </div>
    </div>

    <div class="content-row">
      <!-- 左侧：图表 + 实时订单 -->
      <div class="left-col">
        <div class="chart-card">
          <div class="card-header">
            <span>近7天趋势</span>
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button label="order">订单量</el-radio-button>
              <el-radio-button label="money">营收</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="chartRef" class="chart-box"></div>
        </div>
        <div class="order-list-card">
          <div class="card-header">
            <span>实时订单</span>
            <el-link type="primary" :underline="false" @click="router.push('/order')"
              >查看全部</el-link
            >
          </div>
          <el-table :data="realOrderList" size="small">
            <el-table-column prop="orderNo" label="订单号" />
            <el-table-column prop="name" label="顾客" />
            <el-table-column prop="money" label="金额(元)" />
            <el-table-column prop="statusText" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.statusTag" size="small">{{ scope.row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <el-button link type="primary" size="small">查看</el-button>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <!-- 右侧：快捷入口 + 公告 -->
      <div class="right-col">
        <div class="quick-card">
          <div class="card-header">快捷入口</div>
          <div class="quick-grid">
            <div class="quick-item" @click="router.push('/order')">
              <div class="icon blue">📋</div>
              <div>订单管理</div>
            </div>
            <div class="quick-item" @click="router.push('/dish')">
              <div class="icon orange">🥗</div>
              <div>菜品管理</div>
            </div>
            <div class="quick-item" @click="router.push('/category')">
              <div class="icon purple">📁</div>
              <div>分类管理</div>
            </div>
            <div class="quick-item" @click="router.push('/staff')">
              <div class="icon green">👥</div>
              <div>员工管理</div>
            </div>
            <div class="quick-item" @click="router.push('/shop')">
              <div class="icon cyan">🏪</div>
              <div>店铺管理</div>
            </div>
          </div>
        </div>
        <div class="notice-card">
          <div class="card-header">
            <span>公告通知</span>
            <el-link type="primary" :underline="false">更多</el-link>
          </div>
          <div class="notice-item" v-for="item in noticeList" :key="item.id">
            <div class="title">{{ item.title }}</div>
            <div class="time">{{ item.time }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import type { ECharts } from 'echarts'

const router = useRouter()
const chartRef = ref<HTMLElement | null>(null)
const chartType = ref<'order' | 'money'>('order')
let myChart: ECharts | null = null

// 问候语
const greetText = ref<string>('早上好')
function setGreet() {
  const h = new Date().getHours()
  if (h < 12) greetText.value = '早上好'
  else if (h < 18) greetText.value = '下午好'
  else greetText.value = '晚上好'
}

const stat = ref({
  todayOrder: 28,
  waitAccept: 6,
  waitSend: 8,
  finish: 12,
  cancel: 2,
  income: 1856,
  originIncome: 2020,
  visitor: 312,
  rate: 9.0,
  saleDish: 66,
})

const realOrderList = ref([
  {
    orderNo: '1792555368378',
    name: '王先生',
    money: 38,
    statusText: '待接单',
    statusTag: 'warning',
  },
  {
    orderNo: '1792555433309',
    name: '李女士',
    money: 24,
    statusText: '待派送',
    statusTag: 'primary',
  },
  {
    orderNo: '1792559532919',
    name: '张先生',
    money: 52,
    statusText: '已完成',
    statusTag: 'success',
  },
])

const noticeList = ref([
  { id: 1, title: '平台活动提醒，今天参与满减活动', time: '10:20' },
  { id: 2, title: '新订单预警，请及时接单', time: '09:15' },
])

// 图表数据
const chartDataMap = {
  order: [12, 19, 14, 24, 28, 22, 30],
  money: [320, 460, 380, 520, 640, 510, 720],
}
const xData = ['1号', '2号', '3号', '4号', '5号', '6号', '7号']

const renderChart = () => {
  if (!chartRef.value) return
  if (myChart) myChart.dispose()
  myChart = echarts.init(chartRef.value)
  const option = {
    tooltip: {},
    grid: { left: 10, right: 10, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: xData },
    yAxis: { type: 'value' },
    series: [
      {
        data: chartDataMap[chartType.value],
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.15 },
      },
    ],
  }
  myChart.setOption(option)
}

// 监听切换
watch(chartType, () => {
  renderChart()
})

// 窗口自适应
function resizeChart() {
  myChart?.resize()
}

onMounted(() => {
  setGreet()
  renderChart()
  window.addEventListener('resize', resizeChart)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeChart)
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>

<style scoped>
.dashboard-wrap {
  padding: 16px;
  background: #f5f7fa;
}
.welcome-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #eef7ff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
}
.welcome-card h2 {
  margin: 0 0 6px 0;
}
.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}
.stat-card.blue {
  border-left: 4px solid #409eff;
}
.stat-card.orange {
  border-left: 4px solid #ff9500;
}
.stat-card.purple {
  border-left: 4px solid #9c88ff;
}
.stat-card.green {
  border-left: 4px solid #00b42a;
}
.stat-num {
  font-size: 32px;
  font-weight: bold;
  margin: 8px 0;
}
.stat-desc {
  color: #666;
  font-size: 13px;
  line-height: 1.5;
}
.content-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
}
.left-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.chart-card,
.order-list-card,
.quick-card,
.notice-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: 500;
}
.chart-box {
  height: 260px;
  width: 100%;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.quick-item {
  text-align: center;
  padding: 12px 8px;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.2s;
}
.quick-item:hover {
  background: #f5f7fa;
}
.icon {
  width: 44px;
  height: 44px;
  margin: 0 auto 6px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
}
.icon.blue {
  background: #409eff;
}
.icon.orange {
  background: #ff9500;
}
.icon.purple {
  background: #9c88ff;
}
.icon.green {
  background: #00b42a;
}
.icon.cyan {
  background: #0fc6c2;
}
.notice-item {
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-item .title {
  font-size: 14px;
}
.notice-item .time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
