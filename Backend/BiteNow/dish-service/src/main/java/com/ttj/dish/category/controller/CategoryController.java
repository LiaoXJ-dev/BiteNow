package com.ttj.dish.category.controller;

import com.ttj.common.result.PageResult;
import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.category.dto.CategoryDTO;
import com.ttj.dubbo.domain.category.po.Category;
import com.ttj.dubbo.domain.category.vo.CategoryVO;
import com.ttj.dubbo.service.CategoryService;
import jakarta.validation.Valid;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @DubboReference
    CategoryService categoryService;

    /**
     * 分页查询，增加 type 筛选
     * GET /category/page?pageNum=1&pageSize=10&name=&type=1
     */

    @GetMapping("/list")
    public Result<List<Category>> list(){
        List<Category> list = categoryService.list();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type
    ) {
        PageResult pageResult = categoryService.pageList(pageNum, pageSize, name, type);
        return Result.success(pageResult);
    }
    /**
     * 根据id获取详情
     * GET /category/1
     */
    @GetMapping("/{id}")
    public Result<CategoryVO> getInfo(@PathVariable Long id) {
        CategoryVO vo = categoryService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 新增
     * POST /category
     */
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CategoryDTO dto) {
        categoryService.add(dto);
        return Result.success();
    }

    /**
     * 修改
     * PUT /category
     */
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CategoryDTO dto) {
        categoryService.update(dto);
        return Result.success();
    }

    /**
     * 删除
     * DELETE /category/1
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.deleteById(id);
        return Result.success();
    }

    /**
     * 启用 / 禁用
     * POST /category/changeStatus
     * { "id": 1, "status": 0 }
     */
    @PostMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestBody CategoryDTO dto) {
        categoryService.changeStatus(dto.getId(), dto.getStatus());
        return Result.success();
    }
    /**
     * 获取全部分类（下拉，套餐新增用）
     * GET /category/listByCategoryId
     */
    @GetMapping("/listByCategoryId")
    public Result<List<CategoryVO>> listAll() {
        List<CategoryVO> list = categoryService.listAll();
        return Result.success(list);
    }
}
