import request from '@/utils/request'

export function address(data: any): Promise<any> {
  return request({
    url: `/user/addressBook/${data}`,
    method: 'get',
  })
}
