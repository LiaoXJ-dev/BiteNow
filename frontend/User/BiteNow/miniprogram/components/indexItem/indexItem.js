Component({
  properties: {
    cateItem: { type: Object, value:
      { id:1, img:"http://localhost:8082/upload/20241008_10092125.jpg", title:"内蒙久香烤羊腿羊排", tag:"4.6折", price:"8.53", oldPrice:"18", extra:"盐蒸" }
  
    }
  },  
  methods: {
    goDetail() {
      // 子传父：点击卡片抛事件给页面 
      this.triggerEvent('tapitem', this.properties.item)
    }
  }
})
