import instance from "../../utils/request"

const dishApi = {

  //  获取菜品详情
  async getDishDetail(id) {
    wx.showLoading({ title: '加载中' });
    try {
      const res = await instance.get(`/dish/${id}`)
      const data = res.data.data
      return data
    } catch (err) {
      console.error("获取菜品详情失败：", err)
      wx.showToast({ title: '加载失败,请检查网络', icon: 'none' })
    } finally {
      wx.hideLoading()
    }
  }
}

export default dishApi
