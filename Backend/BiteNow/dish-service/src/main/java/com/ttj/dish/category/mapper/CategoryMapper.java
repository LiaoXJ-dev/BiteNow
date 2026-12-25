package com.ttj.dish.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.category.po.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

}
