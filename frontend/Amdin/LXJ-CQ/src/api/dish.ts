import request from '@/utils/request'

/**
 * 菜品分页查询
 * @param data { page, pageSize, name, categoryId, status }
 */
export function ADishList(data: any): Promise<any> {
  return request({
    url: '/dish/page',
    method: 'get',
    params: data,
  })
}

/**
 * 新增菜品
 * @param data 菜品表单
 */
export function ADishAdd(data: any): Promise<any> {
  return request({
    url: '/dish',
    method: 'post',
    data,
  })
}

/**
 * 修改菜品（含状态切换）
 * @param data { id,...菜品字段 }
 */
export function ADishUpdate(data: any): Promise<any> {
  return request({
    url: '/dish',
    method: 'put',
    data,
  })
}

/**
 * 删除菜品
 * @param id 菜品id
 */
export function ADishDelete(id: number): Promise<any> {
  return request({
    url: `/dish/${id}`,
    method: 'delete',
  })
}

// api 里新增这个上传函数
export function uploadImage(file: File): Promise<any> {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/upload',
    method: 'post',
    data: formData,
    headers: {
      // 不要手动写 Content-Type！axios 会自动带上 boundary
    },
  })
}
