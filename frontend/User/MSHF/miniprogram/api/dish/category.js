import instance from "../../utils/request"

const categroyApi = {

  //  获取购物车数量
  async getCategory() {
    const res = await instance.get("/category/list")
    const data = res.data.data
    return data
  }
}

export default categroyApi
