<template>
  <div class="ai-chat-page">
    <!-- 顶部状态栏 -->
    <div class="chat-header">
      <div class="header-left">
        <span class="status-dot"></span>
        <span class="header-title">智能客服</span>
      </div>
      <span class="header-subtitle">AI ASSISTANT</span>
    </div>

    <!-- 对话区域 -->
    <div class="chat-body" ref="chatScrollRef">
      <!-- 欢迎引导卡片（只在第一条消息时展示） -->
      <div class="welcome-card" v-if="msgList.length <= 1">
        <div class="welcome-top">
          <div class="ai-avatar">AI</div>
          <div class="welcome-text">您好，我是智能客服</div>
        </div>
        <div class="quick-buttons">
          <el-button @click="quickSend('菜单查询')">菜单查询</el-button>
          <el-button @click="quickSend('订单帮助')">订单帮助</el-button>
          <el-button @click="quickSend('营业设置')">营业设置</el-button>
        </div>
      </div>

      <!-- 消息列表 -->
      <div class="chat-message" :class="item.role" v-for="(item, index) in msgList" :key="index">
        <!-- AI 带头像 -->
        <div class="avatar" v-if="item.role === 'ai'">AI</div>
        <div class="message-bubble">
          {{ item.content }}
        </div>
      </div>
    </div>

    <!-- 底部输入区 -->
    <div class="input-area">
      <div class="input-box">
        <textarea
          v-model="msg"
          placeholder="请输入您的问题，回车发送"
          @keydown.enter.prevent="handleSend"
          rows="2"
          class="chat-input"
        ></textarea>
        <el-button class="send-btn" type="primary" @click="handleSend"> 发送 </el-button>
      </div>
      <div class="input-tip">AI 生成内容仅供参考，请核实重要信息</div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { aiChat } from '@/api/ai'
import { ElMessage } from 'element-plus'

const msg = ref('')
const msgList = ref([
  {
    role: 'ai',
    content: '您好，我是智能客服，很高兴为您服务。',
  },
])
const chatScrollRef = ref(null)

const scrollBottom = () => {
  nextTick(() => {
    if (chatScrollRef.value) {
      chatScrollRef.value.scrollTop = chatScrollRef.value.scrollHeight
    }
  })
}

watch(
  msgList,
  () => {
    scrollBottom()
  },
  { deep: true },
)

// 快捷按钮发送
const quickSend = (text) => {
  msg.value = text
  handleSend()
}

const handleSend = async () => {
  const content = msg.value.trim()

  if (!content) {
    ElMessage.warning('请输入内容')
    return
  }

  msgList.value.push({
    role: 'user',
    content,
  })

  msg.value = ''

  const userInfoStr = localStorage.getItem('userInfo')
  const clatForm = {
    memoryId: 0,
    message: content,
  }

  if (userInfoStr) {
    try {
      const userInfo = JSON.parse(userInfoStr)
      clatForm.memoryId = userInfo.id
    } catch (e) {
      console.error('解析 userInfo 失败', e)
    }
  }

  try {
    const res = await aiChat(clatForm)
    msgList.value.push({
      role: 'ai',
      content: res,
    })
  } catch (err) {
    msgList.value.push({
      role: 'ai',
      content: '抱歉，当前服务暂不可用，请稍后再试。',
    })
    console.error(err)
  }
}
</script>

<style scoped>
.ai-chat-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  color: #1f2937;
  overflow: hidden;
  position: relative;
}

/* 移除网格背景，删掉之前的 ::before / ::after 网格 */

.chat-header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #fff;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #22c55e;
}

.header-title {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
}

.header-subtitle {
  font-size: 11px;
  color: #64748b;
  letter-spacing: 2px;
}

.chat-body {
  position: relative;
  z-index: 1;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-body::-webkit-scrollbar {
  width: 6px;
}
.chat-body::-webkit-scrollbar-thumb {
  background: rgba(148, 163, 184, 0.3);
  border-radius: 3px;
}

/* 欢迎卡片 */
.welcome-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  max-width: 420px;
}
.welcome-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}
.welcome-top .ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}
.welcome-text {
  font-size: 18px;
  font-weight: 500;
  color: #333;
}
.quick-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.quick-buttons .el-button {
  background: #f0f7ff;
  border: none;
  color: #409eff;
  border-radius: 20px;
  padding: 0 16px;
}

/* 消息 */
.chat-message {
  display: flex;
  width: 100%;
  gap: 10px;
}
.chat-message.ai {
  justify-content: flex-start;
}
.chat-message.user {
  justify-content: flex-end;
}
.chat-message.user .avatar {
  display: none;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  flex-shrink: 0;
}

.message-bubble {
  max-width: 64%;
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.5;
  border-radius: 14px;
  white-space: pre-line;
  word-break: break-word;
}

.chat-message.ai .message-bubble {
  background: #f0f7ff;
  color: #333;
}
.chat-message.user .message-bubble {
  background: #409eff;
  color: #fff;
}

.input-area {
  position: relative;
  z-index: 1;
  padding: 10px 24px 16px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
  flex-shrink: 0;
}

.input-box {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  padding: 8px 12px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
}

.chat-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  resize: none;
  color: #0f172a;
  font-size: 14px;
  line-height: 1.4;
  padding: 5px 7px;
  max-height: 80px;
}
.chat-input::placeholder {
  color: #94a3b8;
}

.send-btn {
  border-radius: 8px;
  padding: 0 16px;
  height: 34px;
  background: #409eff;
  border: none;
  color: #fff;
  font-weight: 500;
}

.input-tip {
  margin-top: 6px;
  font-size: 11px;
  color: #64748b;
  padding-left: 4px;
}
</style>
