package com.ttj.dubbo.service;



import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.dubbo.domain.cart.dto.Cartdto;
import com.ttj.dubbo.domain.cart.vo.CartVO;

import com.ttj.dubbo.domain.cart.po.Cart;
import com.ttj.dubbo.domain.cart.vo.CartSummaryVo;

import java.util.List;

public interface CartService extends IService<Cart> {

    List<Cart> getList();

    void addCart(Cartdto cartdto);

    CartSummaryVo getCount();

    void removeByItemIds(List<Long> ids);
    /**
     * 根据购物车主键 id 删除一条购物车记录
     */
    void removeById(Long cartId);

    /**
     * 根据菜品 id 集合，批量查询当前用户对应的购物车记录
     * @param userId 用户 id
     * @param dishIdList 菜品 id 列表（分页拉出来的一批菜品 id）
     * @return 购物车列表
     */
    List<CartVO> listByDishIds(Long userId, List<Long> dishIdList);
}
