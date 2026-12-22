import request from '../utils/request'

/**
 * 套餐分页查询
 * GET /setmeal/page
 * params: page, pageSize, name
 */
export function getSetmealPage(params: any): Promise<any> {
  return request({
    url: '/setmeal/page',
    method: 'get',
    params,
  })
}

/**
 * 根据id查询套餐（编辑回显）
 * GET /setmeal/{id}
 */
export function getSetmealById(id: number): Promise<any> {
  return request({
    url: `/setmeal/${id}`,
    method: 'get',
  })
}

/**
 * 新增套餐
 * POST /setmeal
 */
export function addSetmeal(data: any): Promise<any> {
  return request({
    url: '/setmeal',
    method: 'post',
    data,
  })
}

/**
 * 修改套餐
 * PUT /setmeal
 */
export function updateSetmeal(data: any): Promise<any> {
  return request({
    url: '/setmeal',
    method: 'put',
    data,
  })
}

/**
 * 批量删除套餐
 * DELETE /setmeal
 * 参数 ids: List<Long>
 */
export function deleteSetmeal(ids: number[]): Promise<any> {
  return request({
    url: '/setmeal',
    method: 'delete',
    params: {
      ids,
    },
  })
}

/**
 * 套餐启售/停售
 * POST /setmeal/status/{status}
 * status: 1启售 / 0停售，ids批量id数组
 */
export function setSetmealStatus(status: number, ids: number[]): Promise<any> {
  return request({
    url: `/setmeal/status/${status}`,
    method: 'post',
    params: {
      ids,
    },
  })
}
