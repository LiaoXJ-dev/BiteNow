package com.ttj.dubbo.domain.shop.vo;


import lombok.Data;

import java.io.Serializable;

@Data
public class ShopVo implements Serializable {
    public String token;
    private Long id;
    private String username;
    private String phone;
}
