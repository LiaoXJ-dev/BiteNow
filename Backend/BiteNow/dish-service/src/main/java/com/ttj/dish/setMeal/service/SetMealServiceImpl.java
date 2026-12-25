package com.ttj.dish.setMeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttj.dish.setMeal.mapper.SetMealDishMapper;
import com.ttj.dish.setMeal.mapper.SetMealMapper;
import com.ttj.dubbo.domain.set_meal.SetMeal;
import com.ttj.dubbo.domain.set_meal.SetMealDish;
import com.ttj.dubbo.domain.set_meal.dto.SetMealDTO;
import com.ttj.dubbo.service.SetMealService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetMealServiceImpl extends ServiceImpl<SetMealMapper, SetMeal> implements SetMealService {

    @Autowired
    private SetMealDishMapper setMealDishMapper;

    /**
     * 新增套餐+关联菜品
     */
    @Override
    @Transactional
    public void saveWithDish(SetMealDTO dto) {
        // 1.DTO转实体，保存套餐主表
        SetMeal setMeal = new SetMeal();
        BeanUtils.copyProperties(dto, setMeal);
        save(setMeal);

        // 获取新增套餐id
        Long setMealId = setMeal.getId();

        // 2.批量插入套餐菜品关联
        List<SetMealDish> dishList = dto.getDishes();
        if (dishList != null && dishList.size() > 0) {
            dishList.forEach(item -> item.setSetMealId(setMealId));
            setMealDishMapper.insertBatchSomeColumn(dishList);
        }
    }

    /**
     * 根据ID查询套餐（回显编辑）
     */
    @Override
    public SetMealDTO getByIdWithDish(Long id) {
        // 查询套餐主表
        SetMeal setMeal = getById(id);
        SetMealDTO dto = new SetMealDTO();
        BeanUtils.copyProperties(setMeal, dto);

        // 查询关联菜品
        List<SetMealDish> dishList = setMealDishMapper.getBySetMealId(id);
        dto.setDishes(dishList);
        return dto;
    }

    /**
     * 修改套餐 + 更新关联菜品
     */
    @Override
    @Transactional
    public void updateWithDish(SetMealDTO dto) {
        // 1.更新套餐主表
        SetMeal setMeal = new SetMeal();
        BeanUtils.copyProperties(dto, setMeal);
        updateById(setMeal);

        Long setMealId = dto.getId();
        // 2.先删除该套餐原来所有关联菜品
        setMealDishMapper.deleteBySetMealId(setMealId);

        // 3.再批量插入新的菜品关联
        List<SetMealDish> dishList = dto.getDishes();
        if (dishList != null && dishList.size() > 0) {
            dishList.forEach(item -> item.setSetMealId(setMealId));
            setMealDishMapper.insertBatchSomeColumn(dishList);
        }
    }

    /**
     * 批量删除套餐，同时删除关联菜品
     */
    @Override
    @Transactional
    public void removeWithDish(List<Long> ids) {
        // 这里可以加校验：套餐状态是否在售，在售不能删（可选，苍穹外卖必加）
        LambdaQueryWrapper<SetMeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SetMeal::getId, ids);
        wrapper.eq(SetMeal::getStatus, 1);
        long count = count(wrapper);
        if (count > 0) {
            throw new RuntimeException("套餐正在售卖中，不能删除");
        }

        // 1.删除套餐主表数据
        removeByIds(ids);

        // 2.删除套餐关联菜品
        for (Long id : ids) {
            setMealDishMapper.deleteBySetMealId(id);
        }
    }
}
