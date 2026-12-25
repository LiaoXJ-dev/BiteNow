import instance from "../../utils/request"

const cartApi = {

  //  获取购物车数量
  async getCartCount() {
    const res = await instance.get("/cart/getCount")
    console.log('购物车数量接口返回：', res)
console.log('totalCount：', res.data?.data?.totalCount)

    const num = res.data.data.totalCount
    if(num > 0){
      wx.removeTabBarBadge({ index: 3 })
      wx.setTabBarBadge({
        index: 3,
        text: String(num),
      })
    }
    return    num
  },

  //  加入购物车
  async addCart(dish) {
    if (dish.status !== 1) {
      wx.showToast({ title: "菜品已下架", icon: "none" })
      return
    }
    console.log(dish)
    const res = await instance.POST("/cart/addCart",dish)
    wx.showToast({ title: '已加入购物车', icon: 'none' });
    console.log("我需要的数据",res)
    return res.data.code
  },

  //  获取购物车列表
  async getCartList() {
    try {
      const res = await instance.get("/cart/cartList");
      if (res.data && res.data.data) {  
        const list = res.data.data.map(item => ({
          ...item,   
          checked: false
        }));   
        console.log("api里面的list",list)
        return list
      }
    } catch (e) {
      console.log("接口失败", e);
    }
  }
}

export default cartApi
