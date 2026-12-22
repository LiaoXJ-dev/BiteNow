package com.ttj.dish.setMeal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.set_meal.SetMealDish;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SetMealDishMapper extends BaseMapper<SetMealDish> {

    /**
     * 批量插入套餐菜品关联
     */
    void insertBatchSomeColumn(@Param("list") List<SetMealDish> list);

    /**
     * 根据套餐id删除关联菜品
     */
    void deleteBySetMealId(@Param("setMealId") Long setMealId);

    /**
     * 根据套餐id查询关联菜品
     */
    List<SetMealDish> getBySetMealId(@Param("setMealId") Long setMealId);
}
