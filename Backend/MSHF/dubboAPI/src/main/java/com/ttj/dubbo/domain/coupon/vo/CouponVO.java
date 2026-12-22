package com.ttj.dubbo.domain.coupon.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CouponVO {
    private Long id;
    private Long shopId;
    private String title;
    private String subTitle;
    private String rules;
    private Integer discountValue;
    private Integer minAmount;
    private Integer type;
    private Integer stock;
    private Integer status;

    // 秒杀券额外字段
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
}
