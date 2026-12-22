import instance from "../../utils/request"
Page({
  data: {
    orderList: [],
    page: 1,
    pageSize: 10, // 每页10条
    loading: false,
    hasMore: true
  },

  onLoad(options) {
    this.getOrderList()
  },

  // 查询订单列表
  async getOrderList() {
    if (this.data.loading || !this.data.hasMore) return
    this.setData({ loading: true })

    try {
      // 传给后端分页参数 page、pageSize
      const res = await instance.get("/order/page", {
        page: this.data.page,
        pageSize: this.data.pageSize
      })
      console.log("我的订单列表", res)
      if (res.data.code === 1) {
        // pageResult 里面的数组在 records
        const records = res.data.data.records || []
        const total = res.data.data.total || 0
        let newList
        // page=1 下拉刷新，直接覆盖；后面页码追加
        if (this.data.page === 1) {
          newList = records
        } else {
          newList = [...this.data.orderList, ...records]
        }
        // 判断是否还有下一页
        const hasMore = newList.length < total
        this.setData({
          orderList: newList,
          hasMore
        })
      }
    } catch (err) {
      console.error("订单请求失败", err)
    } finally {
      this.setData({ loading: false })
      wx.stopPullDownRefresh()   
    }
  },

  // 下拉刷新：重置页码为1
  onPullDownRefresh() {
    this.setData({
      page: 1,
      hasMore: true
    }, () => {
      this.getOrderList()
    })
  },

  // 上拉触底加载下一页
  onReachBottom() {
    this.setData({
      page: this.data.page + 1
    }, () => {
      this.getOrderList()
    })
  }
})
