import instance from "../../utils/request"

Page({
  data: {
    activeIndex: 0,
    categoryList: [],
    currentGoods: [],
    addDishs: [],
    num: 0,
    cartTotalCount: 0,
    cartTotalPrice: "0.00",
    page: 1,
    pageSize: 10,
    loading: false,
    noMore: false,
    currentCateId: null
  },

  dishCache: Object.create(null),

  async onLoad() {
    await this.categoryList()
    const list = this.data.categoryList || []
    if (list.length > 0) {
      const firstCateId = list[0].id
      await this.loadGoods(firstCateId, true)
    }
    this.fetchCartInfo()
  },

  async categoryList() {
    try {
      const res = await instance.get("/category/list")
      console.log("分类接口返回：", res)
      const records = (res && res.data && res.data.data) || []
      this.setData({ categoryList: records })
    } catch (err) {
      console.error("获取分类失败：", err)
      this.setData({ categoryList: [] })
    }
  },

  async loadGoods(cateId, reset = false) {
    if (this.data.loading) return

    let page
    if (reset) {
      page = 1
      this.setData({
        page: 1,
        currentGoods: [],
        noMore: false,
        currentCateId: cateId
      })
      const cacheItem = this.dishCache[cateId]
      if (cacheItem) {
        this.setData({
          currentGoods: cacheItem.list,
          noMore: cacheItem.list.length >= cacheItem.total
        })
        return
      }
    } else {
      if (this.data.noMore) return
      page = this.data.page
    }

    this.setData({ loading: true })
    try {
      const res = await instance.get("/dish/page", {
        page,
        pageSize: this.data.pageSize,
        categoryId: cateId,
        status: 1
      })
      console.log("菜品接口返回：", res)

      // 关键：一层一层兜底，防止 res / res.data / res.data.data 为 undefined
      const apiData = (res && res.data && res.data.data) || {}
      const records = apiData.records || []
      const total = apiData.total || 0

      let newList
      if (reset) {
        newList = records
      } else {
        newList = [...this.data.currentGoods, ...records]
      }
      const noMore = newList.length >= total

      this.dishCache[cateId] = {
        list: newList,
        total
      }

      this.setData({
        currentGoods: newList,
        noMore,
        page: page + 1
      })
    } catch (err) {
      console.error("加载菜品接口异常：", err)
    } finally {
      this.setData({ loading: false })
    }
  },

  switchCategory(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ activeIndex: index })
    const list = this.data.categoryList
    if (!list[index]) return
    this.loadGoods(list[index].id, true)
  },

  onScrollLower() {
    if (this.data.loading || this.data.noMore) return
    this.loadGoods(this.data.currentCateId, false)
  },

  async fetchCartInfo() {
    try {
      const res = await instance.get("/cart/getCount")
      console.log("购物车接口返回：", res)
      if (res && res.data && res.data.code === 1) {
        const totalCount = res.data.data.totalCount || 0
        const totalPrice = res.data.data.totalPrice || "0.00"
        this.setData({
          cartTotalCount: totalCount,
          cartTotalPrice: totalPrice
        })
        if (totalCount > 0) {
                  wx.removeTabBarBadge({ index: 3 })

          wx.setTabBarBadge({
            index: 3,
            text: String(totalCount)
          })
        }
      }
    } catch (err) {
      console.error("获取购物车数量失败", err)
    }
  },

  // 加入购物车
  async addCart(obj) {
    wx.showToast({ title: "加入成功", icon: "none" })
    try {
      const res = await instance.POST("/cart/addCart", obj)
      console.log("加入购物车返回：", res)
      if (res && res.data && res.data.code === 1) {
        let disharr = [...this.data.addDishs]
        disharr.push(obj)
        this.setData({ addDishs: disharr })
        this.fetchCartInfo()
      }
    } catch (err) {
      console.error("加入购物车失败", err)
    }
  },

  handlechangeSon(e) {
    const obj = e.detail
    obj.num = 1
    console.log("加入购物车",obj)
    this.addCart(obj)
  },

  goSettle() {
    wx.navigateTo({ url: "/pages/settle/settle" })
  }
})  
