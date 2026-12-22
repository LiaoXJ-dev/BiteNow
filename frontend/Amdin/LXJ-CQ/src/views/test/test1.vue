<script setup>
import { ref } from 'vue'
import Test2 from './test2.vue'

const falg = ref(false)

const test = () => {
  falg.value = true
}
const close = () => {
  falg.value = false
}
const confirm = () => {
  falg.value = false
}
</script>

<template>
  <Test2 @close="close" @confirm="confirm" :visible="falg" title="你好"></Test2>

  <button @click="test">打开弹窗</button>
</template>
