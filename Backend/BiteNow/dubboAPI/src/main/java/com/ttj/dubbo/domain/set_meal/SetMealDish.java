package com.ttj.dubbo.domain.set_meal;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("set_meal_dish")
public class SetMealDish {
    private Long id;
    private Long setMealId;
    private Long dishId;
    private Integer copies; // 份数
}
