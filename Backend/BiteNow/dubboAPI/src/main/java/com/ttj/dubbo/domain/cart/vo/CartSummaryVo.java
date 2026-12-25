package com.ttj.dubbo.domain.cart.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

// 实体
@Data
public class CartSummaryVo implements Serializable {
    private Integer totalCount;
    private BigDecimal totalPrice;
}
