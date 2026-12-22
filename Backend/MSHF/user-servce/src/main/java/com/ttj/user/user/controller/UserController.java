package com.ttj.user.user.controller;


import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.user.dto.Dto;
import com.ttj.dubbo.domain.user.po.User;
import com.ttj.dubbo.domain.user.vo.UserVo;
import com.ttj.dubbo.service.UserService;
import com.ttj.user.config.JwtProperties;
import com.ttj.user.util.JwtTool;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/user/user")

@Tag(name = "用户管理")
public class UserController {

@DubboReference
UserService userService;

    @Autowired
    JwtTool jwtTool;
    @Autowired
    JwtProperties jwtProperties;
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result login(@RequestBody Dto dto){
      User user =  userService.wxLogin(dto);


      String  token =  jwtTool.createToken_User(user.getId(),jwtProperties.getTokenTTL());
        UserVo userVo  = new UserVo();
        userVo.setUserId(user.getId());
        userVo.setMoney(user.getMoney());
        userVo.setToken(token);
        userVo.setName(user.getName());
        userVo.setAvatar(user.getAvatar());
      return Result.success(userVo);
    }



    @PostMapping("/pay")
    @Operation(summary = "用户余额支付")
    public void pay(@RequestParam BigDecimal amount,Long userId ){

        System.out.println("到用户支付页面了");
          userService.pay(userId,amount);
    }

    @GetMapping("/test")
    public String test(){
        return "你好你好";
    }


}

