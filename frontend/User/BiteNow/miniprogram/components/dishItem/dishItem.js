Component({
  properties: {
    name: String,
    price: Number,
    image: String,
    goodsId: Number,
    index: Number
  },
  methods: {
    add(e) {
      // 把菜品信息抛回父页面
      const { id, name, price, image } = e.currentTarget.dataset
      console.log(e.currentTarget.dataset)
      this.triggerEvent("changeSon", {
        id,
        name,
        price,
        image
      })
    }
  }
})
