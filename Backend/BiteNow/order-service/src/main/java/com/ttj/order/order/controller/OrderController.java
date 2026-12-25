package com.ttj.order.order.controller;



import com.ttj.dubbo.domain.order.dto.*;
import com.ttj.dubbo.domain.order.vo.OrderVO;
import com.ttj.order.order.service.DubboComsumerTestService;
import com.ttj.common.result.PageResult;
import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.order.vo.OrderStatisticsVO;
import com.ttj.dubbo.domain.order.vo.OrderSubmitVO;
import com.ttj.dubbo.domain.order.po.Orders;
import com.ttj.dubbo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
@Tag(name = "订单模块")
public class OrderController {

    @DubboReference
    OrderService orderService;


    @Resource
    DubboComsumerTestService dubboComsumerTestService;

    // 订单列表
    @GetMapping("pageQuery")
    @Operation(summary ="订单分页查询",description = "根据条件查询订单分页列表")
    public Result pageQuery(Orders order){
      List<Orders> orders = orderService.pageQuery();

        System.out.println("订单列表第一项"+orders.get(0)+"");
      return Result.success(orders);
    }

    @PostMapping("/addOder")
    @Operation(summary ="添加订单")
    public Result addOrder(@RequestBody OrdersSubmitDTO ordersSubmitDTO){
        System.out.println("我的order参数"+ordersSubmitDTO.toString());
        OrderSubmitVO orderSubmitVO =  orderService.addOrder(ordersSubmitDTO);

        //  返回 订单号
        return Result.success(orderSubmitVO);
    }


    // 接单
    @PutMapping("/confirm")
    @Operation(summary ="接单")
    public Result confirm(@RequestBody OrderConfirmDto orderConfirmDto){
         orderService.confirm(orderConfirmDto);
         return Result.success("成功");
    }

    // 取消订单
    @PutMapping("/cancel")
    @Operation(summary ="取消订单")
    public Result cancel(@RequestBody OrderCancelDto orderCancelDto){
        orderService.cancel(orderCancelDto);
        return Result.success("成功");
    }


    @GetMapping("/page")
    @Operation(summary ="订单分页查询")
    public Result Page(OrderQueryDto orderQueryDto){
        System.out.println(orderQueryDto.toString()+"我的参数");
         PageResult pageResult =  orderService.page(orderQueryDto);
         return Result.success(pageResult);

    }


    @GetMapping("/Providetestdubbo")
    public Result testProvide(){
        String order = dubboComsumerTestService.getOrder();
        return Result.success(order);
    }


    @GetMapping("/statics")
    @Operation(summary ="订单状态统计")
    public Result statics(){
        OrderStatisticsVO orderStaticsVo =    orderService.statics();
        return Result.success(orderStaticsVo);
    }
    /**
     * 根据订单id查询订单详情
     * GET /order/{id}
     */
    @GetMapping("/{id}")
    public Result<Orders> getById(@PathVariable Long id) {
        Orders orders = orderService.getOrderById(id);
        if (orders == null) {
            return Result.error("订单不存在");
        }
        return Result.success(orders);
    }
}
