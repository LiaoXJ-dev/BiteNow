package com.ttj.dubbo.domain.set_meal;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("set_meal")
public class SetMeal {
    private Long id;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private Integer status;
    private String image;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createUser;

    // 【接收前端传过来的套餐菜品列表，不存数据库】
    @TableField(exist = false)
    private List<SetMealDish> setMealDishes;
}
