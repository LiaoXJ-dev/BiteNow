package com.ttj.dubbo.domain.order.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    //订单状态 1待付款 2待接单 3 已接单 4 派送中 5 已完成 6 已取消 7 退款
    //订单取消原因
    private String cancelReason;

    private LocalDateTime cancelTime;
}
