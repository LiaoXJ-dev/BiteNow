package com.ttj.dubbo.domain.cart.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


@Data
public class Cartdto implements Serializable {
    //  菜品id
    private Long id;
    private String name;
    private Long userId;
    private Integer type;

    private BigDecimal price;
    private Integer num;
    private String image;

    private Integer status;
}