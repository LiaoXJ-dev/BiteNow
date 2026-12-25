// utils/socket.js
class SocketService {
  constructor() {
    // ws地址
    this.socketUrl = ''
    this.socketTask = null
    // 连接状态
    this.isConnected = false
    // 重连配置
    this.reconnectTimer = null
    this.reconnectCount = 0
    this.maxReconnect = 10
    this.reconnectDelay = 2000
    // 心跳
    this.heartTimer = null
    this.heartInterval = 1000000
    this.heartMsg = { type: 'heartbeat' }
    // 消息队列（断网时缓存）
    this.messageQueue = []

    // 事件回调
    this.onOpen = null
    this.onMessage = null
    this.onClose = null
    this.onError = null
  }

  /**
   * 初始化连接
   * @param {string} url wss地址
   */
  connect(url) {
    if (this.socketTask) {
      this.socketTask.close()
      this.socketTask = null
    }
    this.socketUrl = url
    this.reconnectCount = 0
    this._createSocket()
  }

  _createSocket() {
    console.log('ws开始连接：', this.socketUrl)
    this.socketTask = wx.connectSocket({
      url: this.socketUrl,
      success: () => {
        console.log('wx.connectSocket 调用成功')
      },
      fail: (err) => {
        console.error('ws 创建失败', err)
        this._handleReconnect()
      }
    })

    // 监听打开
    this.socketTask.onOpen(() => {
      console.log('ws 连接成功')
      this.isConnected = true
      this.reconnectCount = 0
      // 连接成功，发送队列里缓存的消息
      this._sendQueueMessage()
      // 开启心跳
      this._startHeartbeat()
      this.onOpen && this.onOpen()
    })

    // 收到消息
    this.socketTask.onMessage((res) => {
      let data
      try {
        data = JSON.parse(res.data)
      } catch (e) {
        data = res.data
      }
      this.onMessage && this.onMessage(data)
    })

    // 连接关闭
    this.socketTask.onClose((res) => {
      console.log('ws 关闭', res)
      this.isConnected = false
      this._stopHeartbeat()
      this.onClose && this.onClose(res)
      // 非主动关闭，自动重连
      if (!this._manualClose) {
        this._handleReconnect()
      }
      this._manualClose = false
    })

    // 错误
    this.socketTask.onError((err) => {
      console.error('ws 错误', err)
      this.isConnected = false
      this._stopHeartbeat()
      this.onError && this.onError(err)
    })
  }

  // 发送消息
  send(data) {
    // 转json字符串
    const msg = typeof data === 'string' ? data : JSON.stringify(data)
    if (this.isConnected) {
      this.socketTask.send({
        data: msg,
        fail: (err) => {
          console.error('发送失败，加入队列', err)
          this.messageQueue.push(msg)
        }
      })
    } else {
      // 未连接，加入队列
      this.messageQueue.push(msg)
      console.log('ws未连接，消息入队')
    }
  }

  // 发送缓存队列消息
  _sendQueueMessage() {
    while (this.messageQueue.length > 0) {
      const msg = this.messageQueue.shift()
      this.socketTask.send({ data: msg })
    }
  }

  // 心跳
  _startHeartbeat() {
    this._stopHeartbeat()
    this.heartTimer = setInterval(() => {
      this.send(this.heartMsg)
    }, this.heartInterval)
  }
  _stopHeartbeat() {
    if (this.heartTimer) {
      clearInterval(this.heartTimer)
      this.heartTimer = null
    }
  }

  // 重连
  _handleReconnect() {
    if (this.reconnectTimer || this.reconnectCount >= this.maxReconnect) return
    this.reconnectCount++
    console.log(`准备重连，第${this.reconnectCount}次`)
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this._createSocket()
    }, this.reconnectDelay)
  }

  // 主动关闭（不再自动重连）
  close() {
    this._manualClose = true
    this._stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.socketTask) {
      this.socketTask.close()
    }
    this.isConnected = false
  }
}

// 全局单例
export const socket = new SocketService()
