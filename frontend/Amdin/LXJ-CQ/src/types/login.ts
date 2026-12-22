// 登录接口返回数据类型
export interface LoginResult {
  code: number
  msg: string
  data: {
    token: string
    userName: string
  }
}

// 登录提交表单参数类型
export interface LoginForm {
  username: string
  password: string
}
