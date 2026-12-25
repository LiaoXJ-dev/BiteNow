import instance from "../../utils/request"
import dishApi from "../../api/dish/dish"
import cartApi from "../../api/dish/cart";

Page({
  data: {
    dish: {},
    num: 1,
    dishId: null
  },
  onLoad(options) {
    // 接收上一页传递过来的菜品id
    const id = options.id;

    console.log(id + "接收到的id")
    this.setData({ dishId: id });
    this.init()
  },



  async init(){
    const data = await dishApi.getDishDetail(this.data.dishId)
    this.setData({
      dish:data
    })
      
  },


  // 请求后端接口获取菜品详情
  async getDishDetail(id) {
    wx.showLoading({ title: '加载中' });
    try {
      const res = await instance.get(`/dish/${id}`)
      this.setData({
        dish: res.data.data
      })
    } catch (err) {
      console.error("获取菜品详情失败：", err)
      wx.showToast({ title: '加载失败,请检查网络', icon: 'none' })
    } finally {
      wx.hideLoading()
    }
  },

  // 预览图片
  previewImg() {
    wx.previewImage({
      urls: [this.data.dish.image]
    })
  },
  minus() {
    let num = this.data.num;
    num--;
    this.setData({ num });
  },
  plus() {
    let num = this.data.num;
    num++;
    this.setData({ num });
  },

  // 加入购物车
  async addCart() {
    this.data.dish.num = this.data.num
    // 加入购物车
   const code = await   cartApi.addCart(this.data.dish)  

      cartApi.getCartCount()
  },

  // 下单
  buyNow() {
    if (this.data.dish.status !== 1) {
      wx.showToast({ title: "菜品已下架", icon: "none" })
      return
    }
    const dish = {
      ...this.data.dish,
      num: this.data.num
    }
    wx.showToast({ title: '请稍等', icon: 'none' });
    setTimeout(() => {
      const data = []
      const dish2 = { ...this.data.dish, num: this.data.num }
      data.push(dish)
      wx.navigateTo({
        url: `/pages/orderDeatail/orderDeatail?info=${encodeURIComponent(JSON.stringify(data))}`,
        success(res) {
          console.log('✅ 路由发起成功，可以正常跳转', res)
        },
        fail(err) {
          console.error('❌ 跳转失败', err)
          wx.showToast({ title: '跳转订单页失败', icon: 'none' })
        },
        complete() {
          console.log('路由接口调用结束')
        }
      })
    }, 1000)

  },


  
  // ========== 新增：秒杀领券方法 ==========
  async getCoupon(e) {
    const couponId = e.currentTarget.dataset.couponid
    console.log("couponId：", couponId)
    wx.showLoading({ title: '领取中...' })
    try {
      // 注意：统一小写 post，和你上面接口保持一致
      const res = await instance.POST(`/api/v1/coupon/seckill/${couponId}`)
      if (res.data.code === 200) {
        wx.showToast({ title: '领取成功！', icon: 'success' })
      } else {
        wx.showToast({ title:"领取失败", icon: "none" })
      }
    } catch (err) {
      console.error("领券异常：", err)
      wx.showToast({ title: err.data?.msg || "领取失败", icon: "none" })
    } finally {
      wx.hideLoading()
    }
  } 
})
