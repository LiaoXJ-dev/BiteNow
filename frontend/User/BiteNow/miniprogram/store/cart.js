import { observable, action } from "mobx-miniprogram"

// 从本地缓存读取初始值
const localCount = wx.getStorageSync("myCount") || 0

export const numStore = observable({
  // 就这一个数字
  count: localCount,

  // 修改
  setCount: action(function (val) {
    this.count = val
    // 持久化到 storage
    wx.setStorageSync("myCount", this.count)
  }),

  // +1
  add: action(function () {
    this.count += 1
    wx.setStorageSync("myCount", this.count)
  }),

  // -1
  sub: action(function () {
    this.count -= 1
    wx.setStorageSync("myCount", this.count)
  })
})
