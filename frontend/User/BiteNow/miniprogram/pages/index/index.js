import cartApi from "../../api/dish/cart"
import categroyApi from "../../api/dish/category"

const app = getApp()
Page({
  data:{

    categoryList: []  

},
    /**
   * 生命周期函数--监听页面加载 
   */
    onLoad(options) {
        this.init()
  }, 
  onShow(){
      this.getCartCount()
  },


//  页面初始化
 async init(){
  //  获取购物车数量
  cartApi.getCartCount()
  //  获取分类数据
  const categoryList = await categroyApi.getCategory()
  this.setData({
    categoryList: categoryList
  })
},

 getCartCount(){
  cartApi.getCartCount()
}


})
