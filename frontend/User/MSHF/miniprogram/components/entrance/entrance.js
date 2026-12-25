import instance from "../../utils/request"

Component({
  properties: {
    cateList: {
      type: Array,
      value: []
    }
  },
  data: {
    page: 1,
    pageSize: 10,
    finished: false,
    loadingMore: false,
    currentTab: 0,
    tabList: ["全部", "鸡胸餐", "沙拉", "汤品", "主食"],
    dishList: []
  },
  lifetimes: {
    attached() {
      this.loadPage(1)
    }
  },
  methods: {
    async loadPage(p) {
      if (this.data.loadingMore || this.data.finished) return
      this.setData({ loadingMore: true })
      try {
        const res = await instance.get("/dish/page", {
          page: p,
          pageSize: this.data.pageSize,
          tabIndex: this.data.currentTab
        })
        const records = res.data?.data?.records ?? []

        if (p === 1) {
          this.setData({
            dishList: records,
            page: 1,
            finished: records.length === 0
          })
        } else {
          if (records.length === 0) {
            this.setData({ finished: true })
          } else {
            this.setData({
              dishList: this.data.dishList.concat(records),
              page: p
            })
          }
        }
      } catch (err) {
        console.error("分页请求失败", err)
      } finally {
        this.setData({ loadingMore: false })
      }
    },

    loadNextPage() {
      this.loadPage(this.data.page + 1)
    },

    switchTab(e) {
      const idx = e.currentTarget.dataset.index
      this.setData({
        currentTab: idx,
        page: 1,
        finished: false,
        dishList: []
      })
      this.loadPage(1)
    },

    goDetail(e) {
      const id = e.currentTarget.dataset.id
      wx.navigateTo({ url: `/pages/dishDetail/dishDetail?id=${id}` })
    },
    onScroll(e){
      console.log(e) 
    }  
  }
})
