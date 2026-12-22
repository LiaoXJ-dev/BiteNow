// index.js
const defaultAvatarUrl = 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0'
import instance from"../../utils/request"

const app = getApp()
Page({
    /**
   * 生命周期函数--监听页面加载 
   */
    onLoad(options) {
  

      this.getList()
      this.getCategory()
  }, 
data:{

    categoryList: []

},
  // 获取购物车数量
async getList() {

  const res = await instance.get("/cart/getCount")
  const num = res.data.data
  if(num > 0){
    wx.setTabBarBadge({
      index: 3,
      text: String(num),
    })
  }
},


//  获取分类数据
async getCategory(){
  const res = await instance.get("/category/list")
  this.setData({
    categoryList: res.data.data
  })
}


})
