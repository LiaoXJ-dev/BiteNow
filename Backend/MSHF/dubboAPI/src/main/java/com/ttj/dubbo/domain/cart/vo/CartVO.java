package com.ttj.dubbo.domain.cart.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartVO implements Serializable {
    private Long id;
    private Long userId;
    private Long dishId;
    private Integer num;
    private String name;
    private String spec;
    private Integer price;
    private String image;
}
