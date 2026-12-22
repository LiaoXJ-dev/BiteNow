package com.ttj.dish.cart.controller;


import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.cart.dto.Cartdto;
import com.ttj.dubbo.domain.cart.po.Cart;
import com.ttj.dubbo.domain.cart.vo.CartSummaryVo;
import com.ttj.dubbo.domain.cart.vo.CartVO;
import com.ttj.dubbo.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "购物车管理")

public class CartController {


        @DubboReference
        CartService cartService;

        @GetMapping("/cartList")
        @Operation(summary = "购物车列表")
        public Result cartList(){
            //  获取购物车列表
          List<Cart> carts =  cartService.getList();
          return  Result.success(carts);
        }


        @PostMapping("/addCart")
        @Operation(summary = "添加购物车")
        public Result addCart(@RequestBody Cartdto cartdto){
            System.out.println(cartdto.toString());
            cartService.addCart( cartdto);

            return Result.success("加入成功");
    }

    /**
     * 根据购物车主键 id 删除购物车
     * DELETE /cart/203
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.removeById(id);
        return Result.success();
    }


    //  获取购物车数量
        @GetMapping("/getCount")
        @Operation(summary = "获取购物车数量")
        public Result getCount(){
            CartSummaryVo cartSummaryVo =     cartService.getCount();
            System.out.println("到这里了我的summary"+cartSummaryVo);
         return Result.success(cartSummaryVo);
        }


        //  删除购物车
        @DeleteMapping("/delete")
        @Operation(summary = "删除购物车")
        public void deleteCartItemByIds(@RequestBody List<Long> ids){
            cartService.removeByItemIds(ids);
        }



    /**
     * 批量查询：传入当前分页拿到的所有 dishId，返回这些菜品对应的购物车记录
     * POST /cart/list-by-dish-ids
     * body: { "dishIdList": [598,439,735,887] }
     */
    @PostMapping("/list-by-dish-ids")
    public Result<List<CartVO>> listByDishIds(
            @RequestBody @NotEmpty List<Long> dishIdList,
            @RequestHeader("user-info") Long userId) {
        List<CartVO> voList = cartService.listByDishIds(userId, dishIdList);
        return Result.success(voList);
    }

}
