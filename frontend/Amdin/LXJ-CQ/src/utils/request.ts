import axios from 'axios'

import { useUserStorageStore } from '@/stores/modules/user'

// 创建 axios实例， 配置基础地址
const request = axios.create({
  baseURL: '/api', // 基地址
  timeout: 10000, // 请求超时 10秒
})

// 请求拦截器： 发请求之前统一处理 （添加token）
request.interceptors.request.use(
  (config: any) => {
    const userStorage = useUserStorageStore()
    config.headers = config.headers || {}
    //  如果仓库有token，
    if (userStorage.token) {
      config.headers['authorization'] = userStorage.token
    } else if (
      !userStorage.token &&
      config.url != '/admin/employee/login' &&
      config.url !== '/admin/employee/regist'
    ) {
      console.log('没有token，并且不是登录页')
      window.location.href = '/login'
      return false
    }
    return config
  },
  (error: any) => {
    Promise.reject(error)
  },
)

//  响应拦截器：后端返回数据统一处理
request.interceptors.response.use(
  (res) => {
    console.log('响应正常')
    console.log(res.data)
    return res.data as any
  },
  (err) => {
    // 请求错误统一处理,弹窗提示

    return Promise.reject(err)
  },
)

export default request
