package com.ttj.api.pojo;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayQuery {
    private BigDecimal amount;
    private String test;
}
