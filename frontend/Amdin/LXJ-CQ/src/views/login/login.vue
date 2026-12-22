<template>
  <div class="login-wrap">
    <div class="login-card">
      <div class="logo-area">
        <img class="logo" src="@/assets/login/icon_logo.png" alt="logo" />
        <h2>点餐管理后台</h2>
        <p class="tip">安全登录，实时接收订单消息</p>
      </div>
      <div class="form-item">
        <input class="input" type="text" v-model="username" placeholder="请输入账号" />
      </div>
      <div class="form-item">
        <input class="input" type="password" v-model="password" placeholder="请输入密码" />
      </div>
      <button class="login-btn" @click="logintest">登录</button>
      <button class="reg-btn" @click="registest">注册账号</button>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/employee'
import router from '@/router'
import { setToken } from '@/utils/Cookies'
import { useUserStorageStore } from '@/stores/modules/user'
export default {
  data() {
    return {
      username: '2714697852',
      password: '123456',
    }
  },
  methods: {
    async logintest() {
      const userstore = useUserStorageStore()
      const str = { username: this.username, password: this.password }
      const res = await login(str)
      if (res.code == 1) {
        // const wsClient = new WebSocketClient(res.data.id, (data) => {
        //   console.log('收到后端推送', data)
        //   ElMessage({ message: '您有新订单，请及时查看', type: 'info', duration: 2500 })
        // })
        setToken(res.data)
        localStorage.setItem('userInfo', JSON.stringify(res.data.token))
        userstore.setTokenVal(res.data.token)

        localStorage.setItem('employeeId', res.data.id)
        router.push('/hello').catch((err) => console.log('跳转失败', err))
      }
    },
    async registest() {
      router.push({ path: '/regist' })
    },
  },
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
.login-wrap {
  width: 100vw;
  height: 100vh;
  /* 轻柔淡渐变 */
  background: linear-gradient(135deg, #fff7ef, #f5f9ff);
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-card {
  width: 380px;
  padding: 42px 34px;
  background: #ffffff;
  border-radius: 24px;
  /* 柔和朦胧阴影，不要太重 */
  box-shadow: 0 8px 32px rgba(255, 178, 107, 0.12);
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.logo-area {
  text-align: center;
  margin-bottom: 10px;
}
.logo {
  width: 70px;
  height: 70px;
  object-fit: contain;
}
h2 {
  color: #3b3b3b;
  font-size: 24px;
  margin-top: 10px;
  font-weight: 600;
}
.tip {
  color: #999;
  font-size: 14px;
  margin-top: 6px;
}
.form-item {
  width: 100%;
}
.input {
  width: 100%;
  height: 48px;
  padding: 0 18px;
  border: 1px solid #e8e8e8;
  border-radius: 14px;
  background: #fafafa;
  color: #444;
  outline: none;
  transition: all 0.28s ease;
}
.input::placeholder {
  color: #b8b8b8;
}
.input:focus {
  border-color: #ffb478;
  box-shadow: 0 0 0 4px rgba(255, 180, 120, 0.18);
  background: #fff;
}
.login-btn {
  width: 100%;
  height: 48px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, #ffb478, #ff9a56);
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.28s ease;
}
.login-btn:hover {
  filter: brightness(1.04);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(255, 154, 86, 0.22);
}
.reg-btn {
  width: 100%;
  height: 46px;
  border: 1px solid #ffb478;
  background: rgba(255, 180, 120, 0.08);
  color: #ff9a56;
  border-radius: 14px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.28s ease;
}
.reg-btn:hover {
  background: rgba(255, 180, 120, 0.16);
}
</style>
