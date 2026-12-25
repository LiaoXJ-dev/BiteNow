package com.ttj.user.employee.controller;


import com.ttj.common.result.Result;
import com.ttj.common.utils.UserContext;
import com.ttj.user.config.JwtProperties;
import com.ttj.dubbo.domain.shop.dto.ShopDTO;
import com.ttj.dubbo.domain.shop.po.Shop;
import com.ttj.dubbo.domain.shop.vo.ShopVo;
import com.ttj.dubbo.service.ShopService;

import com.ttj.user.util.JwtTool;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("shopcontroller")

@RequestMapping("/admin/employee")
@Tag(name = "员工管理")
public class ShopController {


    @DubboReference
    ShopService shopService;

    @Autowired
    JwtProperties jwtProperties;
    @Autowired
    JwtTool jwtTool;

    @PostMapping("/regist")
    @Operation(summary = "员工注册")
    public Result regist(@RequestBody Shop shopPo){
         shopService.addUser(shopPo);
         return Result.success("注册成功");
    }





    @PostMapping("/login")
    @Operation(summary = "员工登录")
    public Result login(@RequestBody ShopDTO shopDTO){
        //  登录： 查询数据库是否有该用户
     Shop shopPo =  shopService.login(shopDTO);
     //  登录成功后，根据 用户信息生成token
      String token =   jwtTool.createToken_Employee(shopPo.getId(),jwtProperties.getTokenTTL());
      //  封装登录成功返回信息(返回给前端)
        System.out.println(token);

        ShopVo shopVo = new ShopVo();
        shopVo.setToken(token);
        shopVo.setUsername(shopPo.getUsername());
        shopVo.setId(shopPo.getId());

        return Result.success(shopVo);
    }


    @GetMapping("/test")
    public Result test(){
//        测试是否同时存在用户id和员工id
        Long userId = UserContext.getUser();
        Long employeeId = UserContext.getEmployee();
        return Result.success("员工id："+employeeId+"用户id："+userId);
    }
}
