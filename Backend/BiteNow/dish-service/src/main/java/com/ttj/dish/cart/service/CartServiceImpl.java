package com.ttj.dish.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttj.common.utils.RedisClient;
import com.ttj.dish.cart.mapper.CatMapper;
import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.domain.cart.dto.Cartdto;
import com.ttj.dubbo.domain.cart.vo.CartVO;
import com.ttj.dubbo.domain.category.dto.CategoryDTO;
import com.ttj.dubbo.domain.cart.po.Cart;
import com.ttj.dubbo.domain.cart.vo.CartSummaryVo;
import com.ttj.dubbo.service.CartService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@DubboService
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CatMapper, Cart> implements CartService {

    @Autowired
    CatMapper catMapper;
    @Autowired
    RedisClient redisClient;

    @Override
    public List<Cart> getList() {
        Long userId = UserContext.getUser();
        String key = "cart:" + userId;

        // 先从 Redis Hash 读取购物车
        List<Cart> cartList = redisClient.hGetAllValues(key, Cart.class);
        if (cartList != null && !cartList.isEmpty()) {
            return cartList;
        }

        // 缓存未命中，查询数据库
        cartList = catMapper.getList();

        if (cartList != null && !cartList.isEmpty()) {
            Map<String, Object> cartMap = new HashMap<>();
            for (Cart cart : cartList) {
                // 如果后续有规格，改成 dishId + ":" + spec
                cartMap.put(cart.getDishId().toString(), cart);
            }
            // 7天过期 + 0~24h随机偏移，防止雪崩
            long baseExpire = 7L * 24 * 60 * 60;
            long randomOffset = new Random().nextLong(24 * 60 * 60);
            long totalExpire = baseExpire + randomOffset;
            redisClient.hPutAll(key, cartMap, totalExpire, TimeUnit.SECONDS);
        } else {
            // ✅ 防缓存穿透：空标记，5分钟
            redisClient.set(key + ":empty", "empty", 5L, TimeUnit.MINUTES);
        }
        // 保证永远不会返回null
        return cartList == null ? new ArrayList<>() : cartList;
    }

    @Override
    public void addCart(Cartdto cartdto) {
        //  先查询，如果没有，就全部加进去，如果有，就只改数量
        System.out.println("cartDto"+cartdto.getId()+cartdto);
        Long userId = UserContext.getUser();
        cartdto.setUserId(userId);
        Cart cart = catMapper.selectByUserIdAndDishId(userId, cartdto.getId());
        System.out.println(cart + "查询的结果");
        cartdto.setUserId(UserContext.getUser());
        if (cart == null) {
            catMapper.addCart(cartdto);
            String key = "cart:" + UserContext.getUser();
            redisClient.del(key);
            // 同时删除空标记
            redisClient.del(key + ":empty");
            System.out.println("添加");
        } else {
            catMapper.updateNum_plus(cartdto.getId());
            String key = "cart:" + UserContext.getUser();
            redisClient.del(key);
            redisClient.del(key + ":empty");
            System.out.println(cartdto.getId());
            System.out.println("更新购物车，数量加1");
        }
    }
    @Override
    public void removeByItemIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        Long userId = UserContext.getUser();
        LambdaQueryWrapper<Cart> wrapper = Wrappers.lambdaQuery();
        wrapper.in(Cart::getId, ids)
                .eq(Cart::getUserId, userId);
        catMapper.delete(wrapper);
        // ========== 新增：删除当前用户购物车缓存 ==========
        String key = "cart:" + userId;
        redisClient.del(key);
        redisClient.del(key + ":empty");
    }


    @Override
    public CartSummaryVo getCount() {
        Long userId = UserContext.getUser();
        CartSummaryVo cartSummary = catMapper.getCount(userId);
        if (cartSummary == null){

        }
        return cartSummary;
    }

    @Override
    public void removeById(Long cartId) {
        // ========== 新增：先查cart拿到userId，删除缓存 ==========
        Cart cart = catMapper.selectById(cartId);
        if (cart != null) {
            Long userId = cart.getUserId();
            String key = "cart:" + userId;
            redisClient.del(key);
            redisClient.del(key + ":empty");
            catMapper.deleteById(cartId);
        }
        else {
            Long userId = cart.getUserId();
            catMapper.updateNum_min(cartId);
            String key = "cart:" + userId;
            redisClient.del(key);
            redisClient.del(key + ":empty");
        }

    }


    @Override
    public List<CartVO> listByDishIds(Long userId, List<Long> dishIdList) {
        if (CollectionUtils.isEmpty(dishIdList)) {
            return Collections.emptyList();
        }
        List<Cart> carts = catMapper.selectByDishIds(userId, dishIdList);
        return carts.stream()
                .map(cart -> CartVO.builder()
                        .id(cart.getId())
                        .userId(cart.getUserId())
                        .dishId(cart.getDishId())
                        .num(cart.getNum())
                        .name(cart.getName())
                        .spec(cart.getSpec())
                        .price(cart.getPrice())
                        .image(cart.getImage())
                        .build())
                .collect(Collectors.toList());
    }
}
