Component({
  properties: {
    // 接收父传过来的数据，prop名称：orderInfo
    orderInfo: {
      type: Object, // 限定类型：String / Number / Boolean / Object / Array
      value: {}     // 默认值（父不传的时候用这个）  
    }
  },
  data: {},
  attached() {
    // 正确读取
    console.log(this.properties.orderInfo)
  },
  getButtonText() {
    // 先拿到数据
    const orderInfo = this.properties.orderInfo
    if (orderInfo != null) {
      if (orderInfo.status === 1) {
        return "取消订单"
      } else {
        // 这里自己补充其他状态文字，比如再来一单
        return "再来一单"
      }
    }
    return ""
  }
})
