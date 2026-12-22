<template>
  <el-container style="height: 100vh">
    <el-aside :width="sidebarWidth" style="background: #ffffff; border-right: 1px solid #eee">
      <div class="logo-box">
        <div class="logo-circle"></div>
        <span v-if="!isCollapse">清禾食宿</span>
      </div>
      <div class="collapse-btn" @click="isCollapse = !isCollapse">
        <!-- <el-icon>
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon> -->
      </div>
      <el-menu
        router
        :collapse="isCollapse"
        :default-active="$route.path"
        background-color="#ffffff"
        text-color="#666"
        active-text-color="#409EFF"
        class="side-menu"
      >
        <el-menu-item index="/hello/dashboard">
          <el-icon><House /></el-icon>
          <template #title>工作台</template>
        </el-menu-item>
        <el-menu-item index="/hello/order">
          <el-icon><Document /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        <el-menu-item index="/hello/dish">
          <el-icon><Dish /></el-icon>
          <template #title>菜品管理</template>
        </el-menu-item>
        <el-menu-item index="/hello/category">
          <el-icon><Menu /></el-icon>
          <template #title>分类管理</template>
        </el-menu-item>
        <el-menu-item index="/hello/setmeal">
          <el-icon><Menu /></el-icon>
          <template #title>套餐管理</template>
        </el-menu-item>
        <el-menu-item index="/hello/employee">
          <el-icon><Shop /></el-icon>
          <template #title>店铺管理</template>
        </el-menu-item>
        <el-menu-item index="/hello/ai">
          <el-icon><MagicStick /></el-icon>
          <template #title>智能小AI</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header
        style="
          background: #ffffff;
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 0 24px;
          border-bottom: 1px solid #eee;
        "
      >
        <div>
          <span class="status-text">营业中</span>
        </div>
        <div class="header-right">
          <span class="setting-text" @click="testNotify">测试来单提醒</span>
          <span class="setting-text" @click="success">测试接单成功</span>

          <el-dropdown @command="handleCommand">
            <span class="user-name">刘小明</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main style="background: #f7f8fa; overflow: auto; padding: 20px">
        <router-view></router-view>
      </el-main>
    </el-container>

    <!-- TransitionGroup：多条通知堆叠，必须绑定 key -->
    <TransitionGroup name="notify-stack" tag="div" class="notify-wrap">
      <div
        v-for="item in notifyList"
        :key="item.id"
        class="order-notify"
        :class="{ 'call-type': item.type === 2 }"
        @mouseenter="pauseTimer(item.id)"
        @mouseleave="resumeTimer(item.id)"
      >
        <div class="notify-header">
          <span class="notify-icon">{{ item.type === 2 ? '催' : '单' }}</span>
          <span class="notify-title">{{ item.title }}</span>
        </div>
        <div class="notify-body">{{ item.message }}</div>
        <span class="notify-close" @click="closeNotify(item.id)">×</span>
      </div>
    </TransitionGroup>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { House, Document, Dish, Menu, Shop, MagicStick } from '@element-plus/icons-vue'
import { WebSocketClient } from '@/utils/websocket'
import { useUserStorageStore } from '@/stores/modules/user'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStorageStore()
const isCollapse = ref(false)
const sidebarWidth = computed(() => (isCollapse.value ? '64px' : '210px'))

let wsClient = null

// 通知数组，存放所有弹窗
const notifyList = ref([])
// 保存每个通知对应的定时器
const timerMap = new Map()
const MAX_NOTIFY_COUNT = 4 // 最多同时展示几条，可以自己改
const DURATION = 4500

// 语音播报
function speakText(text) {
  if (!('speechSynthesis' in window)) {
    console.warn('当前浏览器不支持语音合成')
    return
  }
  // 如果正在说话，先停掉旧语音
  window.speechSynthesis.cancel()

  const utter = new SpeechSynthesisUtterance(text)
  utter.lang = 'zh-CN'
  utter.rate = 1.1 // 语速
  utter.pitch = 1
  utter.volume = 1
  window.speechSynthesis.speak(utter)
}

// 生成唯一 id
function genId() {
  return Date.now() + Math.random().toString(36).slice(2)
}

// 关闭单条
function closeNotify(id) {
  if (timerMap.has(id)) {
    clearTimeout(timerMap.get(id))
    timerMap.delete(id)
  }
  const idx = notifyList.value.findIndex((n) => n.id === id)
  if (idx > -1) notifyList.value.splice(idx, 1)
}

// 暂停倒计时（hover）
function pauseTimer(id) {
  if (timerMap.has(id)) clearTimeout(timerMap.get(id))
}
function resumeTimer(id) {
  const found = notifyList.value.find((n) => n.id === id)
  if (!found) return
  const t = setTimeout(() => closeNotify(id), DURATION)
  timerMap.set(id, t)
}

// 新增一条通知
function pushNotify(title, message, type = 1) {
  // 如果超过最大数量，删掉最早的一条
  if (notifyList.value.length >= MAX_NOTIFY_COUNT) {
    const oldest = notifyList.value.shift()
    if (timerMap.has(oldest.id)) {
      clearTimeout(timerMap.get(oldest.id))
      timerMap.delete(oldest.id)
    }
  }
  const newItem = {
    id: genId(),
    title,
    message,
    type,
  }
  // 新通知放到最前面
  notifyList.value.unshift(newItem)
  const t = setTimeout(() => closeNotify(newItem.id), DURATION)
  timerMap.set(newItem.id, t)
}

function success() {
  if (!wsClient) return
  wsClient.send(
    JSON.stringify({
      type: 'order',
      msg: 'finish',
    }),
  )
}

function showNotify(rawData) {
  console.log('原始收到的数据：', rawData)
  let data
  try {
    data = typeof rawData === 'string' ? JSON.parse(rawData) : rawData
    console.log('您好nin')
    pushNotify('新订单提醒', String(rawData || ''), 1)
    speakText('杰哥杰哥，来单了')
  } catch {
    return
  }
  if (data.type === 1) {
    pushNotify('新订单提醒', data.content || '您有新订单，请及时查看', 1)
    speakText('杰哥杰哥，来单了')
  } else if (data.type === 2) {
    pushNotify('客户催单', data.content || '有客户催单，请留意', 2)
    speakText('有客户催单，请留意')
  }
}

const testNotify = () => {
  showNotify({ type: 1, content: '订单号：112121' })
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    if (wsClient?.close) wsClient.close()
    // 退出时清空所有通知
    notifyList.value.forEach((item) => {
      if (timerMap.has(item.id)) clearTimeout(timerMap.get(item.id))
    })
    timerMap.clear()
    notifyList.value = []
    localStorage.removeItem('employeeId')
    userStore.$reset?.()
    router.push('/login')
  }
}

onMounted(() => {
  const employeeId = userStore.employeeId || localStorage.getItem('employeeId')
  if (!employeeId) {
    console.warn('没有员工 id，不建立 websocket')
    return
  }
  // 构造函数直接传入接收回调，和你写的WebSocketClient类匹配
  wsClient = new WebSocketClient(employeeId, (data) => {
    console.log('收到后端推送：', data)
    showNotify(data)
  })
})

onUnmounted(() => {
  notifyList.value.forEach((item) => {
    if (timerMap.has(item.id)) clearTimeout(timerMap.get(item.id))
  })
  timerMap.clear()
  if (wsClient?.close) wsClient.close()
})
</script>

<style scoped>
.logo-box {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 500;
  color: #222;
  border-bottom: 1px solid #eee;
}
.logo-circle {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background-color: #409eff;
}
.collapse-btn {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  border-bottom: 1px solid #eee;
}
.collapse-btn:hover {
  color: #409eff;
}
.side-menu {
  border-right: none !important;
}
:deep(.el-menu-item) {
  height: 42px;
  line-height: 42px;
  margin: 4px 10px;
  border-radius: 6px;
  padding-left: 8px !important;
}
:deep(.el-menu-item:hover) {
  background-color: #f0f7ff !important;
}
:deep(.el-menu-item.is-active) {
  background-color: #ecf5ff !important;
  font-weight: 500;
}
.status-text {
  font-size: 15px;
  color: #333;
}
.header-right {
  display: flex;
  gap: 16px;
  align-items: center;
}
.setting-text {
  font-size: 14px;
  color: #666;
  cursor: pointer;
}
.setting-text:hover {
  color: #409eff;
}
.user-name {
  font-size: 14px;
  color: #333;
  cursor: pointer;
  display: flex;
  align-items: center;
}

/* 通知容器，固定右上角 */
.notify-wrap {
  position: fixed;
  top: 80px;
  right: 24px;
  z-index: 99999;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-notify {
  width: 320px;
  min-height: 90px;
  padding: 14px 16px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(64, 158, 255, 0.2);
  border-left: 4px solid #409eff;
  box-sizing: border-box;
  position: relative;
}
.order-notify.call-type {
  border-left-color: #f56c6c;
  box-shadow: 0 10px 30px rgba(245, 108, 108, 0.2);
}
.notify-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.notify-icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.order-notify.call-type .notify-icon {
  background: #f56c6c;
}
.notify-title {
  font-size: 15px;
  font-weight: 600;
  color: #222;
}
.notify-body {
  font-size: 13px;
  color: #555;
  line-height: 1.6;
  padding-left: 32px;
}
.notify-close {
  position: absolute;
  top: 12px;
  right: 14px;
  font-size: 18px;
  color: #999;
  cursor: pointer;
  user-select: none;
}
.notify-close:hover {
  color: #409eff;
}

/* TransitionGroup 动画 */
.notify-stack-enter-from {
  transform: translateX(120%);
  opacity: 0;
}
.notify-stack-enter-active {
  transition: all 0.35s ease;
}
.notify-stack-leave-to {
  transform: translateX(120%);
  opacity: 0;
}
.notify-stack-leave-active {
  transition: all 0.3s ease;
}
/* 移除时，剩下的平滑上移 */
.notify-stack-move {
  transition: transform 0.3s ease;
}
</style>
