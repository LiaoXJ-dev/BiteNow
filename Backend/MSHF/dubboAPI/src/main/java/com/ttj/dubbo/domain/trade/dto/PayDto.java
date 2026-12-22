package com.ttj.dubbo.domain.trade.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayDto implements Serializable {

    @Schema(description = "支付单id")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNumber;
    private BigDecimal orderAmount;
    private LocalDateTime orderTime;
}
