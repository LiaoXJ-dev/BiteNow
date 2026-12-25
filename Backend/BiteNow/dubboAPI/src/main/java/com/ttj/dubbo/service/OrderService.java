package com.ttj.dubbo.service;




import com.ttj.common.result.PageResult;
import com.ttj.dubbo.domain.order.dto.*;
import com.ttj.dubbo.domain.order.po.Orders;
import com.ttj.dubbo.domain.order.vo.OrderStatisticsVO;
import com.ttj.dubbo.domain.order.vo.OrderSubmitVO;
import com.ttj.dubbo.domain.order.vo.OrderVO;

import java.util.List;

public interface OrderService  {

    OrderSubmitVO addOrder(OrdersSubmitDTO ordersSubmitDTO);

    List<Orders> pageQuery();

    void confirm(OrderConfirmDto orderConfirmDto);

    void cancel(OrderCancelDto orderCancelDto);

    PageResult page(OrderQueryDto orderQueryDto);

    OrderStatisticsVO statics();

    /**
     * 根据订单 id 查询订单详情
     * @param id 订单主键 id
     * @return 订单详情（含 dishList）
     */
    Orders getOrderById(Long id);

    void pay(OrderPayDTO orderPayDTO,Long userId);
}
