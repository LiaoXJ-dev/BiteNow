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
    dishList: [],
    keyword: "",
    searching: false
  },

  lifetimes: {
    attached() {
      this.loadPage(1)
    },

    detached() {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
        this.searchTimer = null
      }
    }
  },

  methods: {
    async loadPage(p) {
      // 正在加载，或者已经没有更多数据时，不重复请求
      if (this.data.loadingMore || this.data.finished) return

      this.setData({ loadingMore: true })

      try {
        const params = {
          page: p,
          pageSize: this.data.pageSize
        }

        const name = this.data.keyword.trim()
        if (name) {
          params.name = name
        }

        const res = await instance.get("/dish/page", params)
        console.log("这是我的请求结果", res)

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

    onKeywordInput(e) {
      const keyword = e.detail.value

      this.setData({ keyword })

      // 输入时不立即请求，停止输入 400ms 后自动搜索
      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
      }

      this.searchTimer = setTimeout(() => {
        this.searchTimer = null
        this.doSearch()
      }, 400)
    },

    onSearch() {
      // 点击搜索或键盘确认时，取消防抖并立即搜索
      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
        this.searchTimer = null
      }

      this.doSearch()
    },

    async doSearch() {
      if (this.data.searching) return

      this.setData({
        searching: true,
        page: 1,
        finished: false,
        dishList: []
      })

      await this.loadPage(1)

      this.setData({ searching: false })
    },

    clearKeyword() {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
        this.searchTimer = null
      }

      this.setData({
        keyword: "",
        page: 1,
        finished: false,
        dishList: []
      })

      this.loadPage(1)
    },

    switchTab(e) {
      const idx = e.currentTarget.dataset.index

      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
        this.searchTimer = null
      }

      this.setData({
        currentTab: idx,
        page: 1,
        finished: false,
        dishList: [],
        keyword: ""
      })

      this.loadPage(1)
    },

    goDetail(e) {
      const id = e.currentTarget.dataset.id
      wx.navigateTo({
        url: `/pages/dishDetail/dishDetail?id=${id}`
      })
    },

    onScroll(e) {
      console.log(e)
    }
  }
})
