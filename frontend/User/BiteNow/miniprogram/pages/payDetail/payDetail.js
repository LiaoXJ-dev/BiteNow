import instance from "../../utils/request";
import cartApi from "../../api/dish/cart";


Page({
  data: {
    orderNumber: "",
    totalPrice: "177.74",
    subTotal: "167.74",
    deliveryFee: "0",
    remark: "不要香菜，少辣",
    countDown: "15:00",
    payLoading: false,
    timer: null
  }, 

  async onLoad(options) {
    // 如果跳转传了订单号就用传过来的，否则用假号
    console.log(options,"传递的订单号")
    const orderNo = options.orderNumber || "202611110000008888";

    const res = await instance.get(`/order/${orderNo}`)

    const data = res.data.data

    console.log(res)
    this.setData({
      orderNumber: data.number,
      totalPrice: data.amount,
      subTotal: data.amount
    });
    this.startCountDown(15 * 60);
  },

  // 模拟支付
  async handlePay() {
    wx.showToast({
      title: "支付中",
      icon: "loading"
    })
    if (this.data.payLoading) return;
    this.setData({ payLoading: true });
    
    //  支付

    const param = {
      orderNumber: this.data.orderNumber,
      orderAmount:this.data.totalPrice,
    }    
    const res =  await instance.POST("/pay/pay",param)

    if(res.data.code === 1){
      cartApi.getCartCount()
      wx.showToast({
        title: "支付成功",
        icon: "success",
        duration: 1500, 
        success() {
          setTimeout(() => {
            wx.reLaunch({
              url: "/pages/index/index"
            })
          }, 1500)
        }
      })
    }
    
    
    console.log("支付结果",res)
  
  },

  // 倒计时
  startCountDown(seconds) {
    let remain = seconds;
    const timer = setInterval(() => {
      remain--;
      if (remain <= 0) {
        clearInterval(timer);
        wx.showModal({
          title: "提示",
          content: "订单超时，已自动关闭",
          showCancel: false,
          success: () => {
            wx.navigateBack();
          }
        });
        return;
      }
      const m = Math.floor(remain / 60);
      const s = remain % 60;
      this.setData({
        countDown: `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`
      });
    }, 1000);
    this.setData({ timer });
  },

  handleCancel() {
    wx.showModal({
      title: "提示",
      content: "确定放弃本次支付吗？",
      success: (res) => {
        if (res.confirm) {
          clearInterval(this.data.timer);
          wx.navigateBack();
        }
      }
    });
  },

  onUnload() {
    clearInterval(this.data.timer);
  }
})
