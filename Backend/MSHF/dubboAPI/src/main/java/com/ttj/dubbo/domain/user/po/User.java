package com.ttj.dubbo.domain.user.po;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {
    private static  final long serialVersionUID = 1L;

    private Long id;

    //微信用户唯一标识
    private String openid;

    //姓名
    private String name;

    //手机号
    private String phone;

    //性别 0 女 1 男
    private String sex;

    //身份证号
    private String idNumber;

    private int money;
    //头像
    private String avatar;

    /**
     * 登录密码
     */
    private String password;
    /**
     * 支付密码
     */
    private String payPassword;

    //注册时间
    private LocalDateTime createTime;

    //注册时间
    private LocalDateTime lastLoginTime;
}
