package com.ttj.dubbo.domain.set_meal.dto;

import com.ttj.dubbo.domain.set_meal.SetMealDish;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SetMealDTO {
    private Long id; // 新增不传，修改要传
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private Integer status;
    private String image;
    private String description;
    private Long createUser;

    // 套餐包含菜品
    private List<SetMealDish> dishes;
}
