import cartApi from "../../api/dish/cart";
import instance from "../../utils/request";
const app = getApp();

Page({
  data: {
    cartList: [],
    selectAll: false,
    totalPrice: 0,
    hasChecked: false
  },

// ✅ 每次页面显示都会刷新购物车
onShow() {
  this.getCartList();
},

//  获取购物车列表
 async  getCartList() {

    const cartList =await   cartApi.getCartList()
    console.log("我的我的我的cartlist：",cartList)
    this.setData({ cartList: cartList });
    this.calc();
  },

  //  选中的数据
  onCheckChange(e) {
    const id = Number(e.currentTarget.dataset.id);
    const cartList = this.data.cartList.map(item => {
      if (item.id === id) {
        return { ...item, checked: !item.checked };
      }
      return item;
    });
    this.setData({ cartList });
    this.calc();
  },

  // 切换全选
  toggleAll() {
    const newSelectAll = !this.data.selectAll;
    const cartList = this.data.cartList.map(item => ({
      ...item,
      checked: newSelectAll
    }));
    this.setData({
      cartList,
      selectAll: newSelectAll
    });
    this.calc();
  },


  //  计算
  calc() {
    const { cartList } = this.data;
    console.log("我的购物车列表",cartList)
    const checkedItems = cartList.filter(item => item.checked);
    const totalPrice = checkedItems.reduce((sum, item) => {
      return sum + item.price * item.num;
    }, 0);
    const selectAll = cartList.length > 0 && cartList.every(item => item.checked);
    const hasChecked = cartList.some(item => item.checked);
    this.setData({
      totalPrice,
      selectAll,
      hasChecked
    });
  },

   async onNumChange(e) {
    const { id, type } = e.currentTarget.dataset;
    const list = JSON.parse(JSON.stringify(this.data.cartList));
    const target = list.find(v => v.id === Number(id));
    if (!target) return;

    if (type === "minus") {

      if (target.num <= 1) {
        wx.showModal({
          title: "提示",  
          content: "确定删除该商品？",
          success: res => {
            if (res.confirm) {   
              this.batchDel([Number(id)]);
            }
          }
        });
        return;
      }
      const res = await instance.DELETE(`/cart/${id}`);
      target.num--;
    } else {
      target.num++;
    }
    this.setData({ cartList: list });
    this.calc();
  },

  deleteSelected() {
    const checkedItems = this.data.cartList.filter(item => item.checked);
  
    const ids = checkedItems.map(i => i.id);
    if (!ids.length) return;

    wx.showModal({
      title: "提示",
      content: `确定删除选中 ${ids.length} 件商品？`,
      success: res => {
        if (res.confirm) {
          this.batchDel(ids);
        }
      }
    });
  },

  async batchDel(ids) {
    console.log(ids)
    try {
      await instance.DELETE("/cart/delete",  ids );
      const cartList = this.data.cartList.filter(item => !ids.includes(item.id));
      this.setData({ cartList });
      this.calc();
      wx.showToast({ title: "删除成功", icon: "success" });
      cartApi.getCartCount()
    } catch (err) {
      wx.showToast({ title: "删除失败", icon: "none" });
    }
  },

  //  去结算
  goSettle() {
    const checkedItems = this.data.cartList.filter(item => item.checked);
    console.log(checkedItems,'选中的购物车选项')
    if (!checkedItems.length) {
      return wx.showToast({ title: "请选择商品", icon: "none" });
    }
    const infoStr = encodeURIComponent(JSON.stringify(checkedItems));
    wx.navigateTo({
      url: `/pages/orderDeatail/orderDeatail?info=${infoStr}`
    });
  },

});
