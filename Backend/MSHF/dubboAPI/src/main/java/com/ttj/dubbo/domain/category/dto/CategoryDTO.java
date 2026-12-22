package com.ttj.dubbo.domain.category.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CategoryDTO implements Serializable{
    private Long id;
    private String name;
    private Integer type;
    private BigDecimal sort;
    private String image;
    private Integer status;

}
