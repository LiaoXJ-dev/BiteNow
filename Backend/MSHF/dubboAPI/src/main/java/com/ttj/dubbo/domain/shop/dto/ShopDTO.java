package com.ttj.dubbo.domain.shop.dto;


import lombok.Data;

import java.io.Serializable;

@Data
public class ShopDTO implements Serializable {
    private String username;
    private String password;
}
