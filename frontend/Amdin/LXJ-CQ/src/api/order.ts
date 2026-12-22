import type { OrderRow } from '@/types'
import request from '@/utils/request'

export function orderList(data: any): Promise<any> {
  return request({
    url: '/order/page',
    method: 'GET',
    params: data,
  })
}

export function statistics(): Promise<any> {
  return request({
    url: '/order/statics',
    method: 'GET',
  })
}

//  提交订单
export function confirm(data: any): Promise<any> {
  return request({
    url: '/order/confirm',
    method: 'put',
    params: data,
  })
}

//  接单
export function handleOrder(data: any): Promise<any> {
  return request({
    url: '/order/confirm',
    method: 'put',
    data: data,
  })
}

//  取消单
export function cancelOrder(data: any): Promise<any> {
  return request({
    url: '/order/cancel',
    method: 'put',
    data: data,
  })
}

//  获取订单状态
export function OrderStatus(): Promise<any> {
  return request({
    url: '/order/statics',
    method: 'get',
  })
}
