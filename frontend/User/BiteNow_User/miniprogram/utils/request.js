class WxReqest{

  //  get请求
  get(url,data = {},config= {}){
    return this.request(Object.assign({url,data,method:"GET"},config))
  }
  //  post请求
  POST(url,data = {},config= {}){
    return this.request(Object.assign({url,data,method:"POST"},config))
  }

  //  put    
    PUT(url,data = {},config= {}){
      return this.request(Object.assign({url,data,method:"PUT"},config))
    }
  
  //  DELET  
  DELETE(url,data = {},config= {}){
    return this.request(Object.assign({url,data,method:"DELETE"},config))
  }

  defaults={
      baseURL:"http://192.168.49.9:8090",// 请求基地址
      url:"", // 接口的请求路径
      data:null,
      method:"GET", 
      header:{
        "Content-type":"application/json"// 设置数据的交互格式
      },
      timeout:60000//  默认超时时长
  }
  //  可以用于创建和初始化类的属性和方法  
    
  //   
  constructor (params = {}){  

    // 通过 Object.assign 方法合并请求参数
    // 注意： 需要传入的参数，覆盖默认的参数，因此传入的参数需要放到最后
     this.defaults =   Object.assign({},this.defaults,params)
  }
  
  // request 实例方法接受一个对象类型的参数  
  // 属性值和 wx.request 方法调用时传递的参数保持一致
  request(option){

    const token = wx.getStorageSync('token')
    let header = {
      "content-type":"application/json"
    }

    if(token){ 
      header.authorization = token
      this.defaults.header = header

    }

    // 注意： 需要先合并完整的请求地址 {baseurl + url}


    option.url = this.defaults.baseURL +option.url 
    option = {...this.defaults,...option}


    return new Promise((resolve, reject) => {
      wx.request({
        ...option,
        // 当接口调用成功时， success 触发  
        success:(res)=>{  
          console.log("成功") 
          resolve(res)
        },
        //  当接口调用失败时会触发
        fail:(e)=>{
          console.log("失败",e)
          reject(e)
        }
      })
    })
  }
}


//  实例化代码        

const instance = new WxReqest({
  baseURL:"http://192.168.49.8:8090" //基地址
})

module.exports = instance
