<!-- src/components/Modal.vue -->
<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="modelValue" class="modal-mask" @click.self="handleClose">
        <div class="modal-box">
          <!-- 头部插槽 -->
          <div class="modal-header">
            <slot name="header">
              <span class="modal-title">{{ title }}</span>
            </slot>
            <span v-if="showClose" class="close-btn" @click="handleClose">×</span>
          </div>
          <!-- 默认内容插槽 -->
          <div class="modal-body">
            <slot />
          </div>
          <!-- 底部插槽 -->
          <div class="modal-footer">
            <slot name="footer">
              <button @click="handleClose">取消</button>
              <button @click="handleConfirm">确定</button>
            </slot>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '提示',
  },
  showClose: {
    type: Boolean,
    default: true,
  },
})

const emit = defineEmits(['update:modelValue', 'confirm', 'close'])

const handleClose = () => {
  emit('update:modelValue', false)
  emit('close')
}
const handleConfirm = () => {
  emit('confirm')
}

// ESC键关闭弹窗
const onEsc = (e) => {
  if (e.key === 'Escape' && props.modelValue) {
    handleClose()
  }
}
onMounted(() => {
  window.addEventListener('keydown', onEsc)
})
onUnmounted(() => {
  window.removeEventListener('keydown', onEsc)
})
</script>

<style scoped>
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}
.modal-box {
  width: 480px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}
.modal-title {
  font-size: 16px;
  font-weight: 600;
}
.close-btn {
  font-size: 22px;
  cursor: pointer;
  color: #666;
}
.modal-body {
  padding: 20px;
  min-height: 80px;
}
.modal-footer {
  padding: 14px 20px;
  border-top: 1px solid #eee;
  text-align: right;
  gap: 10px;
  display: flex;
  justify-content: flex-end;
}
.modal-footer button {
  padding: 6px 16px;
  cursor: pointer;
}
/* 过渡动画 */
.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.2s ease;
}
.modal-enter-from .modal-box,
.modal-leave-to .modal-box {
  transform: scale(0.9);
}
.modal-enter-active .modal-box,
.modal-leave-active .modal-box {
  transition: transform 0.2s ease;
}
</style>
