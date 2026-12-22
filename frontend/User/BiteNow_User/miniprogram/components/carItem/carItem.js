Component({
  properties: {
    itemId: Number,
    name: String,
    image: String,
    price: Number,
    num: Number,
    checked: {
      type: Boolean,
      value: false
    }
  }, 
  methods: {
    onCheckChange(e) {
      const isChecked = e.detail.value.includes(String(this.properties.itemId));
      this.triggerEvent("checkchange", {
        id: this.properties.itemId,
        checked: isChecked
      });
    },
    changeNum(e) {
      this.triggerEvent("numchange", {
        id: this.properties.itemId,
        type: e.currentTarget.dataset.type
      })
    }
  }
})
