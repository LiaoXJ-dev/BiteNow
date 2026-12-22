package com.ttj.order.trade.pojo;

import lombok.Data;

import java.io.Serializable;

@Data
public class PaySuccessMsg implements Serializable {
    private String orderNo;
    private Long userId;
}
