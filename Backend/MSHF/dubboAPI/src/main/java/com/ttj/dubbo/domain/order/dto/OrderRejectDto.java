package com.ttj.dubbo.domain.order.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRejectDto {

    private Long id;
    //订单取消原因
    private String cancelReason;
}
