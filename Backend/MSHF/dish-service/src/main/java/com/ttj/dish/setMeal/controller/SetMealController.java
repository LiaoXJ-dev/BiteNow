package com.ttj.dish.setMeal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.set_meal.SetMeal;
import com.ttj.dubbo.domain.set_meal.dto.SetMealDTO;
import com.ttj.dubbo.service.SetMealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/setmeal")
@Tag(name = "套餐管理")
public class SetMealController {

    @Autowired
    private SetMealService setMealService;

    /**
     * 新增套餐
     */
    @PostMapping
    @Operation(summary = "新增套餐")
    public Result save(@RequestBody SetMealDTO setMealDTO) {
        setMealService.saveWithDish(setMealDTO);
        return Result.success();
    }

    /**
     * 根据id查询套餐（回显编辑）
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询套餐")
    public Result<SetMealDTO> get(@PathVariable Long id) {
        SetMealDTO dto = setMealService.getByIdWithDish(id);
        return Result.success(dto);
    }

    /**
     * 修改套餐
     */
    @PutMapping
    @Operation(summary = "修改套餐")
    public Result update(@RequestBody SetMealDTO setMealDTO) {
        setMealService.updateWithDish(setMealDTO);
        return Result.success();
    }

    /**
     * 批量删除套餐
     */
    @DeleteMapping
    @Operation(summary = "批量删除套餐")
    public Result delete(@RequestParam List<Long> ids) {
        setMealService.removeWithDish(ids);
        return Result.success();
    }

    /**
     * 套餐分页查询（列表）
     */
    @GetMapping("/page")
    @Operation(summary = "套餐分页查询")
    public Result<Page<SetMeal>> page(int page, int pageSize, String name) {
        Page<SetMeal> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<SetMeal> wrapper = Wrappers.lambdaQuery();
        wrapper.like(name != null, SetMeal::getName, name);
        setMealService.page(pageInfo, wrapper);
        return Result.success(pageInfo);
    }

    /**
     * 套餐起售/停售
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "套餐起售停售")
    public Result status(@PathVariable Integer status, @RequestParam List<Long> ids) {
        SetMeal setMeal = new SetMeal();
        setMeal.setStatus(status);
        LambdaUpdateWrapper<SetMeal> wrapper = Wrappers.lambdaUpdate();
        wrapper.in(SetMeal::getId, ids);
        setMealService.update(setMeal, wrapper);
        return Result.success();
    }
}
