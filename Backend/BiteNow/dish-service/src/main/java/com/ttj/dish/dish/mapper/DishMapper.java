package com.ttj.dish.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttj.dubbo.domain.dish.dto.DishPageQueryDTO;
import com.ttj.dubbo.domain.dish.po.Dish;
import com.ttj.dubbo.domain.dish.vo.DishVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    @Select("select * from dish")
    List<Dish> dishList();

    /**
     * MP 自定义分页，第一个参数必须是 IPage
     */
    IPage<DishVo> pageQuery(IPage<DishVo> page, @Param("dto") DishPageQueryDTO dishPageQueryDTO);

    @Select("select id,name,category_id,price,status,image from dish where id = #{id}")
    DishVo dishDetail(Long id);
}
