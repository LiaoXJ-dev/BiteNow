package com.ttj.dubbo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.common.result.PageResult;
import com.ttj.dubbo.domain.category.dto.CategoryDTO;
import com.ttj.dubbo.domain.category.po.Category;
import com.ttj.dubbo.domain.category.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    /**
     * 新增分类
     */
    void add(CategoryDTO dto);

    /**
     * 修改分类
     */
    void update(CategoryDTO dto);

    /**
     * 根据id查询详情
     */
    CategoryVO getDetail(Long id);

    // 改造：增加 type
    PageResult pageList(Integer pageNum, Integer pageSize, String name, Integer type);
    /**
     * 删除
     */
    void deleteById(Long id);

    // 新增：状态切换
    void changeStatus(Long id, Integer status);

    // 新增：下拉全部
    List<CategoryVO> listAll();
}