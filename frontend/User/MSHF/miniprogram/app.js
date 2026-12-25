import { socket } from "./utils/websocket"

App({
  globalData: {
    userId: null,
    // 角色：user 普通用户 / employee 员工
    userRole: null,
    socketMsg: null
  },

  onLaunch() {
    // 不要在这里自动连接！登录成功后手动调用 initSocket()

    this.initSocket("user")
  },

  /**
   * 初始化websocket连接
   * 调用时机：登录成功之后
   * @param {String} role  'user' | 'employee'
   */
  initSocket(role) {
    const userId = this.globalData.userId

    console.log(userId,"我的userid")
    if (!userId || !role) {
      console.warn("userId 或 role 为空，不发起ws连接")
      return
    }
    this.globalData.userRole = role
    const sid = `${role}:${userId}`
    const wsUrl = `ws://localhost:8090/ws/${sid}`
    console.log("准备连接ws地址：", wsUrl)

    socket.connect(wsUrl)

    socket.onOpen = () => {
      console.log("✅ ws连接成功，sid =", sid)
    }

    socket.onMessage = (data) => {
      console.log('📩 全局收到ws消息', data)
      this.globalData.socketMsg = data
    
      // 判断是不是字符串（后端直接发文本）
      if (typeof data === 'string') {
        

        const audio = wx.createInnerAudioContext()
        audio.src = "/static/alert.mp3"
        audio.play()

        setTimeout(() => {
          wx.showModal({
            title: "订单提醒",
            content: data,
            showCancel: false
          })
        }, 2000)
        
        return
      }
    
      // 走到这里说明是json对象，才有type
      if (data.type === 'new_order') {
        wx.showModal({
          title: '新订单提醒',
          content: '您有新订单！',
          showCancel: false
        })
        // 音频放到success回调，规避微信自动播放限制
        const audio = wx.createInnerAudioContext()
        audio.src = "/static/alert.mp3"
        audio.play()
      }
    }
    

    socket.onClose = (res) => {
      console.log('❌ ws关闭', res)
    }

    socket.onError = (err) => {
      console.error('❌ ws错误：', err)
    }
  }
})
