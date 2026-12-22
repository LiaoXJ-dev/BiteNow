import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/Cookies'

export const useUserStorageStore = defineStore('userStorage', () => {
  // 声明响应式state，初始化从cookies读取token
  const token = ref(getToken() || '')

  // get方法（computed只读）
  const getTokenVal = computed(() => {
    return token.value
  })

  // set方法（action 修改）
  function setTokenVal(val: string) {
    token.value = val
    setToken(val) // 同步写入cookie
  }

  // 清空token
  function clearTokenVal() {
    token.value = ''
    removeToken()
  }

  // 必须return，对外暴露
  return {
    token,
    getTokenVal,
    setTokenVal,
    clearTokenVal,
  }
})
