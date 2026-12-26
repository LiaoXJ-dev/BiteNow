package com.ttj.dish.cart.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.cart.dto.Cartdto;
import com.ttj.dubbo.domain.category.dto.CategoryDTO;
import com.ttj.dubbo.domain.cart.po.Cart;
import com.ttj.dubbo.domain.cart.vo.CartSummaryVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CatMapper extends BaseMapper<Cart> {



    @Select("select * from cart")
    List<Cart> getList();


    @Select("select * from cart where name= #{name}")
    Cart queryByName(String name);


    @Insert("insert into cart(user_id,num,name,price,image,dish_id,create_time,update_time) " +
            "values(#{userId},#{num},#{name},#{price},#{image},#{id},now(),now()) ")
    void addCart(Cartdto categoryDTO);


    @Update("update cart set num = num+1 where dish_id =#{id}")
    void updateNum_plus(Long id);

    @Update("update cart set num = num-1 where dish_id =#{id}")
    void updateNum_min(Long id);
    @Select("SELECT IFNULL(SUM(num), 0) AS totalCount, " +
            "IFNULL(SUM(num * price), 0) AS totalPrice " +
            "FROM cart " +
            "WHERE user_id = #{id}")
    CartSummaryVo getCount(Long id);


    /**
         * 根据 userId + 一批 dishId 查询购物车
         */
        @Select("<script>" +
                "select id,user_id,dish_id,num,name,spec,price,image " +
                "from cart " +
                "where user_id = #{userId} " +
                "and dish_id in " +
                "<foreach collection='dishIdList' item='did' open='(' separator=',' close=')'>" +
                "#{did}" +
                "</foreach>" +
                "</script>")
        List<Cart> selectByDishIds(@Param("userId") Long userId,
                                   @Param("dishIdList") List<Long> dishIdList);


    Cart selectByUserIdAndDishId(@Param("userId") Long userId,
                                 @Param("dishId") Long dishId);


}
