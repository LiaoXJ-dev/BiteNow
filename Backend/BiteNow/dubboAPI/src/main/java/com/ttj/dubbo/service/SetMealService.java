package com.ttj.dubbo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.dubbo.domain.set_meal.SetMeal;
import com.ttj.dubbo.domain.set_meal.dto.SetMealDTO;
import java.util.List;

public interface SetMealService extends IService<SetMeal> {

    /**
     * 新增套餐，同时保存套餐菜品关联
     */
    void saveWithDish(SetMealDTO setMealDTO);

    /**
     * 根据id查询套餐，包含关联菜品（编辑回显）
     */
    SetMealDTO getByIdWithDish(Long id);

    /**
     * 修改套餐，同时更新套餐菜品关联
     */
    void updateWithDish(SetMealDTO setMealDTO);

    /**
     * 批量删除套餐，同时删除关联菜品
     */
    void removeWithDish(List<Long> ids);
}
