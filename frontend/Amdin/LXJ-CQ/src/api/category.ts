import request from '@/utils/request'

/**
 * 分页查询分类
 * GET /category/page
 */
export function CategoryList(data: any): Promise<any> {
  return request({
    url: '/category/page',
    method: 'get',
    params: data,
  })
}

/**
 * 新增分类
 * POST /category
 */
export function addCategory(data: any): Promise<any> {
  return request({
    url: '/category',
    method: 'post',
    data,
  })
}

/**
 * 修改分类
 * PUT /category
 */
export function updateCategory(data: any): Promise<any> {
  return request({
    url: '/category',
    method: 'put',
    data,
  })
}

/**
 * 删除分类
 * DELETE /category/{id}
 */
export function delCategory(id: number): Promise<any> {
  return request({
    url: `/category/${id}`,
    method: 'delete',
  })
}

// ========== 后端目前还没有下面这两个接口，先注释 ==========
export function changeStatus(data: any): Promise<any> {
  return request({
    url: '/category/changeStatus',
    method: 'post',
    data,
  })
}
export function CategoryIds(): Promise<any> {
  return request({
    url: '/category/listByCategoryId',
    method: 'get',
  })
}
