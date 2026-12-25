package com.ttj.order.trade.service;

import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.service.UserService;
import com.ttj.order.trade.pojo.PaySuccessMsg;
import com.ttj.order.trade.webSocket.WebSocketServer;
import com.ttj.api.client.UserClient;
import com.ttj.dubbo.domain.trade.dto.PayDto;
import com.ttj.dubbo.service.TradeService;
import com.ttj.order.trade.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;


@DubboService
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    @Autowired
    TradeMapper tradeMapper;
    @Autowired
    private WebSocketServer webSocketServer;
    @DubboReference
    UserService userService;
    private final RabbitTemplate rabbitTemplate;
     private  final UserClient userClient;
    @Override
    public void pay(PayDto payDto) {

        // 基于用户余额进行扣减(重要业务)
        Long userId = UserContext.getUser();
            userService.pay(userId,payDto.getOrderAmount());
        // 修改支付单状态（重要业务）


        // 修改订单状态（不重要业务）
        // 使用rabbitmq进行操作

        PaySuccessMsg paySuccessMsg = new PaySuccessMsg();
        paySuccessMsg.setOrderNo(payDto.getOrderNumber());
        paySuccessMsg.setUserId(userId);
        rabbitTemplate.convertAndSend("pay.direct","pay.success",paySuccessMsg);

        //  付款成功，推送给前端
       Long employeeId = UserContext.getEmployee();

        System.out.println("到这里了"+employeeId);
        webSocketServer.sendToSid("6",payDto.getOrderNumber());

    }

    @Override
    public void test() {
        //
        rabbitTemplate.convertAndSend("pay.direct","pay.success","你好");
    }
}
