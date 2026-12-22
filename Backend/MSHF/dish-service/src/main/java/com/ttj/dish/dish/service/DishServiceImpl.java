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

        String dishPage = "cache:dish:" + dto.getPage()+"."+dto.getCategoryId()+"."+dto.getStatus();
        String dishTotal = "cache:total:"+dto.getCategoryId()+"."+dto.getStatus();

        // 1.从redis读取缓存
        String dishJson = stringRedisTemplate.opsForValue().get(dishPage);
        String totalStr = stringRedisTemplate.opsForValue().get(dishTotal);
        // 2。判断缓存是否存在
       if (StrUtil.isNotBlank(dishJson) && StrUtil.isNotBlank(totalStr)){
           //  3.存在，就返回
           List<Dish> dishList = JSONUtil.toList(dishJson, Dish.class);
           Integer total = Integer.parseInt(totalStr);

           System.out.println("现在有缓存"+total);

           return new PageResult(total,dishList);

       }

       // 4. 不存在，就查询数据库··························································

        Page<Dish> page = new Page<>(dto.getPage(), dto.getPageSize());
        System.out.println(page.getTotal()+page.getPages());
        // sql语句
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(Dish::getName, dto.getName());
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(Dish::getCategoryId, dto.getCategoryId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Dish::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(Dish::getCreateTime);


        //  数据库返回的结果···································································
        Page<Dish> pageData = this.page(page, wrapper);

        //  Todo 5.存在，就写入redis
        //  存数据
        Long ttl  = 30* 60L;
        stringRedisTemplate.opsForValue().set(dishPage,JSONUtil.toJsonStr(pageData.getRecords()),ttl, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(dishTotal, String.valueOf(pageData.getTotal()),ttl, TimeUnit.SECONDS);

        //  从数据库返回数据
        System.out.println("现在没有缓存,从数据库获取");
        return new PageResult(pageData.getTotal(), pageData.getRecords());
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
