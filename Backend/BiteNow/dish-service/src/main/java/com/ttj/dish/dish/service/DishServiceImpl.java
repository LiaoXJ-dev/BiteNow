package com.ttj.dish.dish.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttj.common.result.PageResult;
import com.ttj.common.utils.BeanUtils;
import com.ttj.dish.dish.mapper.DishMapper;
import com.ttj.dubbo.domain.dish.dto.DishDTO;
import com.ttj.dubbo.domain.dish.dto.DishPageQueryDTO;
import com.ttj.dubbo.domain.dish.po.Dish;
import com.ttj.dubbo.service.DishService;
import jakarta.annotation.Resource;
import org.apache.dubbo.common.json.JsonUtil;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@DubboService

public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Resource
     private StringRedisTemplate stringRedisTemplate;
    @Override
    public PageResult pageQuery(DishPageQueryDTO dto) {
        // 1. 构造缓存 Key
        String name = StringUtils.hasText(dto.getName())
                ? dto.getName().trim()
                : "";

        String dishPageKey = "cache:dish:"
                + dto.getPage() + ":"
                + dto.getPageSize() + ":"
                + dto.getCategoryId() + ":"
                + dto.getStatus() + ":"
                + name;

        String dishTotalKey = "cache:total:"
                + dto.getCategoryId() + ":"
                + dto.getStatus() + ":"
                + name;

        // 2. 从 Redis 读取缓存
        String dishJson = stringRedisTemplate.opsForValue().get(dishPageKey);
        String totalStr = stringRedisTemplate.opsForValue().get(dishTotalKey);

        if (StrUtil.isNotBlank(dishJson) && StrUtil.isNotBlank(totalStr)) {
            List<Dish> dishList = JSONUtil.toList(dishJson, Dish.class);
            Long total = Long.parseLong(totalStr);

            System.out.println("命中菜品分页缓存，total={}"+total);
            return new PageResult(total, dishList);
        }

        // 3. 缓存不存在，查询数据库
        Page<Dish> page = new Page<>(dto.getPage(), dto.getPageSize());

        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(name)) {
            wrapper.like(Dish::getName, name);
        }

        if (dto.getCategoryId() != null) {
            wrapper.eq(Dish::getCategoryId, dto.getCategoryId());
        }

        if (dto.getStatus() != null) {
            wrapper.eq(Dish::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(Dish::getCreateTime);

        Page<Dish> pageData = this.page(page, wrapper);

        List<Dish> records = pageData.getRecords();
        long total = pageData.getTotal();

        // 4. 写入 Redis
        // 即使结果为空也缓存，避免大量无效请求反复查询数据库
        long ttl = 30 * 60L;

        stringRedisTemplate.opsForValue().set(
                dishPageKey,
                JSONUtil.toJsonStr(records),
                ttl,
                TimeUnit.SECONDS
        );

        stringRedisTemplate.opsForValue().set(
                dishTotalKey,
                String.valueOf(total),
                ttl,
                TimeUnit.SECONDS
        );

        System.out.println("未命中菜品分页缓存，查询数据库，total={}"+total);

        return new PageResult(total, records);
    }

    @Override
    public void addDish(DishDTO dto) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dto, dish);
        save(dish);
    }

    @Override
    public void updateDish(DishDTO dto) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dto, dish);
        updateById(dish);
    }

    @Override
    public void deleteById(Long id) {
        removeById(id);
    }


    @Override
    public void updateStatus(Integer status, List<Long> ids) {
        LambdaUpdateWrapper<Dish> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Dish::getId, ids)
                .set(Dish::getStatus, status);
        update(wrapper);
    }


    @Override
    public DishDTO getDishById(Long id) {
        Dish dish = this.getById(id);
        if (dish == null) {
            return null;
        }
        DishDTO dto = new DishDTO();
        BeanUtils.copyProperties(dish, dto);
        return dto;
    }
}
