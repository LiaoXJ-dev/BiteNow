package com.ttj.dubbo.domain.order.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class OrderStatisticsVO implements Serializable {
    //待接单数量
    private Integer waitOrder;

    //待派送数量
    private Integer waitDeliver;

    //派送中数量
    private Integer deliveryInProgress;


}
