import request from '@/utils/request'

export function aiChat(data: any): Promise<any> {
  return request({
    url: '/Ai/AIChat',
    method: 'post',
    data: data,
    timeout: 600000,
  })
}
