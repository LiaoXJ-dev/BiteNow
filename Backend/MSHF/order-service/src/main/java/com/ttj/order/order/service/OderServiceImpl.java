package com.ttj.order.order.service;


import com.alibaba.fastjson2.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ttj.common.result.PageResult;
import com.ttj.common.utils.BeanUtils;
import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.domain.order.dto.*;
import com.ttj.dubbo.domain.order.vo.OrderStatisticsVO;
import com.ttj.dubbo.domain.order.vo.OrderSubmitVO;
import com.ttj.dubbo.domain.order.po.Orders;
import com.ttj.order.order.mapper.OrderMapper;
import com.ttj.dubbo.service.OrderService;
import com.ttj.order.trade.webSocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@DubboService
public class OderServiceImpl implements OrderService  {

    @Autowired
    OrderMapper orderMapper;


    @Autowired
    WebSocketServer webSocketServer;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public OrderSubmitVO addOrder(OrdersSubmitDTO ordersSubmitDTO) {

        System.out.println(ordersSubmitDTO.getDishList().getClass());
        // 生成订单号
        String.valueOf(System.currentTimeMillis());

        //        生成唯一uuid

        //  获取用户id
        Long userId =   UserContext.getUser();

        // 订单表
        Orders order = new Orders();

        String jsonStr = JSON.toJSONString(ordersSubmitDTO.getDishList());
        //  加入数据
        order.setOrderTime(LocalDateTime.now());
        order.setPayStatus(Orders.UN_PAID);
        order.setStatus(Orders.PENDING_PAYMENT);
        order.setNumber( String.valueOf(System.currentTimeMillis()));
        order.setUserId(userId);
        order.setAmount(new BigDecimal(String.valueOf(ordersSubmitDTO.getPrice())));



        order.setDishList(ordersSubmitDTO.getDishList());
        System.out.println(order);
        orderMapper.addOrder(order);

        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(order.getId())
                .orderTime(order.getOrderTime())
                .orderNumber(order.getNumber())
                .orderAmount(order.getAmount())
                .build();

        //  删除购物车
        return orderSubmitVO;

    }

    @Override
    public List<Orders> pageQuery() {

       List<Orders> orders =  orderMapper.pageQuery();
        return orders;
    }

    @Override
    public void confirm(OrderConfirmDto orderConfirmDto) {

        //  根据订单id和状态重置订单

        orderMapper.confirm(orderConfirmDto);
    }


    //  取消订单
    @Override
    public void cancel(OrderCancelDto orderCancelDto) {
        LocalDateTime now = LocalDateTime.now();
        orderCancelDto.setCancelTime(now);
        orderMapper.cancel(orderCancelDto);
    }



    //   分页查询
    @Override
    public PageResult page(OrderQueryDto orderQueryDto) {
        // 打印入参
        Long userId = UserContext.getUser();
        orderQueryDto.setUserId(userId);
        PageHelper.startPage(orderQueryDto.getPage(), orderQueryDto.getPageSize());
        Page<Orders> page = (Page<Orders>) orderMapper.page(orderQueryDto);

        // 打印分页结果
            return new PageResult(page.getTotal(),page.getResult());
    }

    @Override
    public OrderStatisticsVO statics() {
        OrderStatisticsVO orderStatisticsVO =new OrderStatisticsVO();
        Integer  waitOrder =   orderMapper.statics(2);
        Integer  waitdeliver =   orderMapper.statics(3);
        Integer  deliver = orderMapper.statics(4);
        orderStatisticsVO.setWaitOrder(waitOrder);
        orderStatisticsVO.setWaitDeliver(waitdeliver);
        orderStatisticsVO.setDeliveryInProgress(deliver);

        return orderStatisticsVO;
    }

    @Override
    public Orders getOrderById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("订单 id 不能为空");
        }
        Orders orders = orderMapper.selectById(id);
        if (orders == null) {
            log.warn("根据 id 未找到订单：{}", id);
            return null;
        }
        Orders vo = new Orders();
        BeanUtils.copyProperties(orders, vo);
        return vo;
    }

    @Override
    public void pay(OrderPayDTO orderPayDTO,Long userId) {
        System.out.println("我的参数"+orderPayDTO);
         int status =   orderMapper.pay(orderPayDTO);

         //  5分钟后变成配送中


        //   15分钟后向前端发送消息，等用户
        System.out.println("！！！！！！！！！！！！！！！！userid"+userId);
        webSocketServer.sendToSid("user:"+userId,"您的外卖已送达，请确认收获");

    }

}
