import instance from "../../utils/request"

Page({
  data: {
    Orderdetail: {},
    dishList: [],
    remark: "",
    flag: true
  },

  onLoad(options) {
    console.log("=== onLoad 进来了 ===")
    console.log(options.info, "我的options")

    if (!options.info) {
      console.error("没有拿到 options.info！")
      return
    }

    try {
      const raw = decodeURIComponent(options.info)
      console.log("解码之后 raw：", raw)
      const dishs = JSON.parse(raw)

      if (!Array.isArray(dishs) || dishs.length === 0) {
        wx.showToast({ title: "商品数据为空", icon: "none" })
        return
      }

      const sumPrice = dishs.reduce((sum, item) => {
        return sum + Number(item.price) * Number(item.num)
      }, 0)
      const sumFixedNum = parseFloat(sumPrice.toFixed(2))

      this.setData({
        dishList: dishs,
        "Orderdetail.price": sumFixedNum
      }, () => {
        console.log("最终总价：", this.data.Orderdetail.price)
      })

      console.log(sumPrice, "我的sumprice")
      console.log("解析成功 dish：", dishs)
    } catch (err) {
      console.error("解析失败！", err)
      wx.showToast({ title: "订单数据异常", icon: "none" })
    }
  },

  onRemarkInput(e) {
    console.log(e.detail.value)
    this.setData({
      remark: e.detail.value
    })
  },

  // 提交订单
  async goPay() {
    if (!this.data.flag) return
    this.setData({ flag: false })

    // 如果是订单备注，放到 Orderdetail.remark
    const { dishList, remark } = this.data
    this.setData({
      "Orderdetail.dishList": dishList,
      "Orderdetail.address": "茶林镇探花村土菜馆",
      "Orderdetail.remark": remark
    })

    try {
      // 修正接口名 addOder → addOrder 
      const res = await instance.POST("/order/addOder", this.data.Orderdetail)
      console.log("下单返回：", res)  

      // 判断业务成功
      if (res.data.code !== 1) {
        wx.showToast({ title: res.data.msg || "下单失败", icon: "none" })
        this.setData({ flag: true })
        return
      }

      const orderdata = res.data.data
      console.log(res,"返回的订单数据")
      const ids = dishList.map(item => item.id)

            // ✅ 在跳转之前删除购物车，避开 success 里 this 失效
            const delRes = await instance.DELETE("/cart/delete", ids)
            console.log("要删除的购物车id：", ids)
            const countData = await instance.get("/cart/getCount")
            console.log("我的购物车数量",countData)
            const num = countData.data.data
            if(num > 0){
              wx.setTabBarBadge({
                index: 3,
                text: String(num),
              })
            }

      wx.redirectTo({  
        url: `/pages/payDetail/payDetail?orderNumber=${orderdata.orderNumber}`,success(){
        },
        fail(err) {
          console.log("跳转支付页失败", err)
        }
      })
        } catch (e) {
      console.error("下单异常：", e)
      wx.showToast({ title: "下单失败", icon: "none" })
    } finally {
      this.setData({ flag: true })
    }
  }
})
