package com.ttj.dubbo.domain.order.dto;


import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OrderQueryDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int page;

    private int pageSize;

    private String number;

    private String phone;
    //分类id
    private Integer categoryId;

    //状态 0表示禁用 1表示启用
    private Integer status;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private Long userId;
}
