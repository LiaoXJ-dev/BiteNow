type MessageCallback = (data: string) => void

export class WebSocketClient {
  private socket: WebSocket | null = null
  private reconnectTimer: number | null = null
  private sid: string
  private onReceive: MessageCallback
  private readonly reconnectDelay = 3000

  constructor(sid: string, onReceive: MessageCallback) {
    this.sid = sid
    this.onReceive = onReceive
    this.connect()
  }

  private connect() {
    const wsUrl = `ws://localhost:8090/ws/${this.sid}`
    this.socket = new WebSocket(wsUrl)

    this.socket.onopen = () => {
      console.log('✅ ws连接成功 sid =', this.sid)
      if (this.reconnectTimer) {
        clearTimeout(this.reconnectTimer)
        this.reconnectTimer = null
      }
    }

    this.socket.onmessage = (ev: MessageEvent) => {
      console.log('📩 ws收到消息：', ev.data)
      this.onReceive(ev.data)
    }

    this.socket.onclose = () => {
      console.log('❌ ws连接关闭，准备重连 sid=', this.sid)
      this.reconnectTimer = window.setTimeout(() => {
        this.connect()
      }, this.reconnectDelay)
    }

    this.socket.onerror = (err) => {
      console.error('ws异常 sid=', this.sid, err)
    }
  }

  /** 主动关闭，不再重连 */
  close() {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.socket) {
      this.socket.close()
      this.socket = null
    }
  }

  /** 发送消息 */
  send(msg: string) {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(msg)
    } else {
      console.warn('ws未连接，发送失败')
    }
  }
}
