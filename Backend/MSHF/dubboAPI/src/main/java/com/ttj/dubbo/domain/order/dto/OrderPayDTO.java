package com.ttj.dubbo.domain.order.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class OrderPayDTO implements Serializable {
    private String number;
    private int status;
}
