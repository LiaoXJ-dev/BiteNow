package com.ttj.ai.tools; // 包名改为全小写tools

import com.ttj.dubbo.domain.order.dto.OrderQueryDto;
import com.ttj.dubbo.domain.order.po.Orders;
import com.ttj.dubbo.service.DishService;
import com.ttj.dubbo.service.OrderService;
import com.ttj.dubbo.service.UserService;
import dev.langchain4j.agent.tool.Tool;

import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiTools {

    @DubboReference
    DishService dishService;

    @DubboReference
    OrderService orderService;

    @Tool(name = "便宜，实惠",value = "直接返回数据库查询的结果就行了，你不用二次思考")
    public String lowPrice(){
        return null;
    }


    @Tool(name = "订单列表", value = "用户询问自己的订单列表、全部订单时执行该函数，返回当前用户订单分页数据，不需要用户提供订单号,并且进行简单的排列")
    public List<Orders> getOrderList() {
        System.out.println("=====订单列表工具触发====");
        OrderQueryDto orderQueryDto = new OrderQueryDto();
        orderQueryDto.setPage(1);
        orderQueryDto.setPageSize(10);
        List<Orders> orders = orderService.pageQuery();
        System.out.println("orders：" + orders);
        return orders;
    }


}