package com.ttj.dubbo.domain.category.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CategoryVO implements Serializable {
    private Long id;
    private String name;
    private Integer type;
    private Integer sort;
    private String image;
    private Integer status;
    private String updateTime;
}