import type { LoginResult } from '@/types/login'
import request from '../utils/request'

export function login(data: any): Promise<LoginResult> {
  return request({
    url: '/admin/employee/login',
    method: 'post',
    data: data,
  })
}

export const userLogout = (params: any) => {
  return request({
    url: `/admin/employee/logout`,
    method: 'post',
    params,
  })
}

export function userList(data: any): Promise<any> {
  return request({
    url: '/admin/employee/page',
    method: 'get',
    params: data,
  })
}

export function regist(data: any): Promise<any> {
  return request({
    url: '/admin/employee/regist',
    method: 'post',
    data: data,
  })
}
