import instance from "../../utils/request";
const app = getApp()
Page({
  data: {
    userInfo: {
      userId: 0,
      money: 0,
      name: "",
      token: ""
    }
  },
  onLoad(options) {
    this.login();
  },

  async login() {
    wx.login({
      success: async (res) => {
        const code = res.code;
        if (!code) {
          wx.showToast({ title: "获取登录凭证失败", icon: "none" });
          return;
        }
        try {
          const result = await instance.POST("/user/user/login", {
            code: code
          });
          const userData = result.data.data
          this.setData({
            userInfo: userData
          });
          const token = userData.token;
          const userId = userData.userId
          console.log("用户信息", userData);

          // ✅ 同时存 token 和 userId 到本地缓存
          wx.setStorageSync("token", token);
          wx.setStorageSync("userId", userId);

          // ✅ 赋值给全局 + 启动ws连接（普通用户 user）
          app.globalData.userId = userId
          app.initSocket("user")

          // 获取购物车数量
          const resCart = await instance.get("/cart/getCount")
          const total = resCart.data.data.totalCount
          wx.setTabBarBadge({
            index: 3,
            text: String(total)
          })

        } catch (err) {
          console.error("登录请求异常：", err);
          wx.showToast({ title: "登录失败，请重试", icon: "none" });
        }
      },
      fail() {
        wx.showToast({ title: "微信登录调用失败", icon: "none" });
      }
    });
  },

  orderList() {
    console.log("触发了");
    wx.navigateTo({
      url: "/pages/orderList/orderList"
    });
  }
});
