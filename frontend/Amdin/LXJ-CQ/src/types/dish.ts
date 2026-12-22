// 菜品风味
export interface DishFlavor {
  id: number
  dishId: number
  name: string
  value: string
}

// 菜品主项
export interface DishItem {
  id: number
  name: string
  categoryId: number
  price: number
  image: string
  description: string
  status: number
  flavors: DishFlavor[]
}

// 查询参数
export interface DishSearchParams {
  page: number
  pageSize: number
  name: string | null
  categoryId: number | null
  status: number | null
}

// 新增菜品入参
export type DishAddForm = Omit<DishItem, 'id'>

// 更新菜品入参
export interface DishUpdateForm extends Partial<DishAddForm> {
  id: number
}

// 后端通用分页返回
export interface PageResult<T> {
  records: T[]
  total: number
}

// 后端统一返回包装
export interface ApiResult<T> {
  code: number
  data: T
  msg?: string
}
