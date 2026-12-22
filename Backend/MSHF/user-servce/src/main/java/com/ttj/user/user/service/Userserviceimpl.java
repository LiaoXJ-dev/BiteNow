package com.ttj.user.user.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import com.ttj.common.constant.MessageConstant;
import com.ttj.common.exception.LoginFailedException;
import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.domain.user.dto.Dto;
import com.ttj.dubbo.domain.user.po.User;
import com.ttj.dubbo.service.UserService;
import com.ttj.user.user.mapper.UserMapper;
import com.ttj.common.properties.WeChatProperties;

import com.ttj.common.utils.HttpClientUtil;

import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;

@DubboService
@RequiredArgsConstructor
public class Userserviceimpl implements UserService {


    // 微信服务接口地址
    public  static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";
    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper userMapper;
    @Override
    public User wxLogin(Dto userLoginDTO) {
        // 调用微信接口服务，获取当前用户的openID
        HashMap<String, String> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code",userLoginDTO.getCode());
        map.put("grant_type","authorize_code");
        String json = HttpClientUtil.doGet(WX_LOGIN, map);

        System.out.println(json+"我的json");
        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        // 判断 openID是否为空，如果为空则表示失败，抛出业务异常
        if (openid ==null){
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        // 判断用户是否为新用户
        User user= userMapper.getByOpenid(openid);
        // 如果是新用户，自动完成注册
        if (user == null){
            user = User.builder()
                    .openid(openid)
                    .money(1000)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }else {
            user.setLastLoginTime(LocalDateTime.now());
            System.out.println("我的user"+user);
            userMapper.updateUser(user);
        }

        return user;
    }


    //  付款
    @Override
    public void pay(Long userId,BigDecimal money) {

        //查询余额

        System.out.println(userId+"我的用户id");
        userMapper.pay(userId,money);
    }


}
