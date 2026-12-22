Page({
  data: {
    inputVal: "",
    msgList: [
      {
        id: 1,
        type: "ai",
        content: "今晚想吃什么",
        showTime: true,
        timeText: "今天 18:30"
      }
    ],
    scrollId: ""
  },

  goBack() {
    wx.navigateBack()
  },

  onInput(e) {
    this.setData({
      inputVal: e.detail.value
    })
  },

  sendMsg() {
    const text = this.data.inputVal.trim()
    if (!text) return
    const list = this.data.msgList
    const newId = Date.now()
    list.push({
      id: newId,
      type: "user",
      content: text
    })
    this.setData({
      msgList: list,
      inputVal: "",
      scrollId: "msg-" + newId
    })

    // AI 模拟回复，后续替换成你的后端请求
    setTimeout(() => {
      const replyId = Date.now() + 1
      list.push({
        id: replyId,
        type: "ai",
        content: "收到，正在为你安排"
      })
      this.setData({
        msgList: list,
        scrollId: "msg-" + replyId
      })
    }, 900)
  }
})
