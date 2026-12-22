export interface OrderRow {
  id: number // id
  number: string // 订单号
  status: number // 订单状态
  userId: number
  addressBookId: number
  orderTime: string
  checkoutTime: string
  payMethod: number
  payStatus: number
  amount: string
  remark: string
  userName: string
  phone: string
  address: string
  consignee: string
  cancelReason: string
  rejectionReason: string
  cancelTime: string
  estimatedDeliveryTime: string
  deliveryStatus: number
  deliveryTime: string
  packAmount: number
  tablewareNumber: number
  tablewareStatus: number
  orderDishes: string
  orderDetailList: OrderDetail[]
}

// src/types/orders.ts
export interface OrderDetail {
  id: number
  /**名称 */
  name: string
  /**订单id */
  orderId: number
  /**菜品id */
  dishId: number | null
  /**套餐id */
  setmealId: number | null
  /**口味 */
  dishFlavor: string | null
  /**数量 */
  number: number
  /**金额 */
  amount: string
  /**图片 */
  image: string | null
}

export interface RequestModelType {
  page: number
  pageSize: number
  number: string | null
  phone: string | null
  status: number | null
  beginTime: string | null
  endTime: string | null
}
