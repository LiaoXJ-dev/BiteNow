package com.ttj.dubbo.domain.dish.po;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishItem {
    //菜品名称
    private String name;

    //菜品价格
    private BigDecimal price;


    // 菜品图片
    private String image;
    // 菜品数量
    private Integer num;
}
