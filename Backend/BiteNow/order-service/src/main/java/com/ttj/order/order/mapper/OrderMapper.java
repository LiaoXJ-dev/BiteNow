package com.ttj.order.order.mapper;


import com.github.pagehelper.Page;
import com.ttj.dubbo.domain.order.dto.OrderPayDTO;
import com.ttj.dubbo.domain.order.po.Orders;
import com.ttj.dubbo.domain.order.dto.OrderCancelDto;
import com.ttj.dubbo.domain.order.dto.OrderConfirmDto;
import com.ttj.dubbo.domain.order.dto.OrderQueryDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper {





    void addOrder(Orders orders);


    List<Orders> pageQuery();


    @Update("update orders set status = #{status} where number = #{id} ")
    void confirm(OrderConfirmDto orderConfirmDto);

    @Update("update orders set `cancel_reason` = #{cancelReason}, status = 6 ,cancel_Time =#{cancelTime} where number = #{id} ")
    void cancel(OrderCancelDto orderCancelDto);


    List<Orders> page(OrderQueryDto orderQueryDto);


    @Select("select count(*) from orders where status = #{status}")
    Integer statics(int status);

    Orders selectById(Long id);

    @Update("update orders set status = #{status} where number = #{number}")
    int pay(OrderPayDTO orderPayDTO);
}
