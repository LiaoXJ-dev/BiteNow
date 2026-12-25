package com.ttj.dubbo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.common.result.PageResult;
import com.ttj.dubbo.domain.dish.dto.DishDTO;
import com.ttj.dubbo.domain.dish.dto.DishPageQueryDTO;
import com.ttj.dubbo.domain.dish.po.Dish;
import com.ttj.dubbo.domain.dish.vo.DishVo;

import java.util.List;

public interface DishService extends IService<Dish> {
    PageResult pageQuery(DishPageQueryDTO dto);
    void addDish(DishDTO dto);
    void updateDish(DishDTO dto);
    void deleteById(Long id);
    /**
     * 批量修改菜品状态
     * @param status 状态
     * @param ids    id列表
     */
    void updateStatus(Integer status, List<Long> ids);

    DishDTO getDishById(Long id);
}
