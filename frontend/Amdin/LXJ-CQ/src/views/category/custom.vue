<template>
  <div>{{ props.title }}</div>

  <!-- 遮罩层 -->
  <div v-if="visible" class="modal-mask" @click.self="handleClose">
    <!-- 弹窗主体 -->
    <div class="modal-container">
      <div class="modal-header">
        <span class="modal-title">{{ title }}</span>
        <span class="modal-close" @click="handleClose">×</span>
      </div>
      <!-- 默认插槽：弹窗内容 -->
      <div class="modal-body">
        <slot>
          <test></test>
        </slot>
      </div>
      <!-- 底部插槽（可自定义按钮） -->
      <div class="modal-footer" v-if="showFooter">
        <slot name="footer">
          <button @click="handleClose">取消</button>
          <button class="confirm-btn" @click="handleConfirm">确定</button>
        </slot>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'
import Test from '../test/test.vue'

// props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '弹窗标题',
  },
  showFooter: {
    type: Boolean,
    default: true,
  },
})

// 事件
const emit = defineEmits(['close', 'confirm'])

const handleClose = () => {
  emit('close')
}
const handleConfirm = () => {
  emit('confirm')
}
</script>

<style scoped>
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.modal-container {
  width: 480px;
  background: #fff;
  border-radius: 8px;
}
.modal-header {
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eee;
}
.modal-title {
  font-size: 16px;
  font-weight: bold;
}
.modal-close {
  font-size: 22px;
  cursor: pointer;
  color: #666;
}
.modal-body {
  padding: 20px;
}
.modal-footer {
  padding: 14px 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid #eee;
}
.confirm-btn {
  background: #409eff;
  color: #fff;
  border: none;
  padding: 6px 14px;
  border-radius: 4px;
}
</style>
