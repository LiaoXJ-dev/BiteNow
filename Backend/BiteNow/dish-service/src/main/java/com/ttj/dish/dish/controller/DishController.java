package com.ttj.dish.dish.controller;

import com.ttj.common.result.PageResult;
import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.dish.dto.DishDTO;
import com.ttj.dubbo.domain.dish.dto.DishPageQueryDTO;

import com.ttj.dubbo.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dish")
@Slf4j


@Tag(name = "菜品管理")
public class DishController {

    @DubboReference
    DishService dishService;

    /**
     * 分页查询 GET /dish/page
     */
    @GetMapping("/page")
    @Operation(summary = "菜品分页查询")
    public Result<PageResult> page(  DishPageQueryDTO dto) {
        log.info("菜品分页查询：{}", dto);
        PageResult pageResult = dishService.pageQuery(dto);
        return Result.success(pageResult);
    }

    /**
     * 新增菜品 POST /dish
     */
    @PostMapping
    @Operation(summary = "新增菜品")
    public Result<String> add(@RequestBody DishDTO dto) {
        log.info("新增菜品：{}", dto);
        dishService.addDish(dto);
        return Result.success("新增成功");
    }

    /**
     * 修改菜品（状态切换也走这个） PUT /dish
     */
    @PutMapping
    @Operation(summary = "修改菜品")
    public Result<String> update(@RequestBody DishDTO dto) {
        log.info("修改菜品：{}", dto);
        dishService.updateDish(dto);
        return Result.success("修改成功");
    }

    /**
     * 删除菜品 DELETE /dish/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜品")
    public Result<String> delete(@PathVariable Long id) {
        log.info("删除菜品 id={}", id);
        dishService.deleteById(id);
        return Result.success("删除成功");
    }


    @GetMapping("/{id}")
    @Operation(summary = "根据菜品ID查询详情")
    public Result<DishDTO> getById(@PathVariable Long id) {
        log.info("查询菜品详情 id = {}", id);
        DishDTO dishDTO = dishService.getDishById(id);
        if (dishDTO == null) {
            return Result.error("菜品不存在");
        }
        return Result.success(dishDTO);
    }
}
