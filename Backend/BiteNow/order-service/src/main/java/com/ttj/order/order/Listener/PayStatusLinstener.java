package com.ttj.order.order.Listener;


import com.ttj.dubbo.domain.order.dto.OrderPayDTO;
import com.ttj.dubbo.service.OrderService;
import com.ttj.order.trade.pojo.PaySuccessMsg;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PayStatusLinstener {

    @DubboReference
    OrderService orderService;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "trade.pay.success.queue",durable = "true"),
                    exchange = @Exchange(name = "pay.direct"),
                    key = "pay.success"))
        public void listenPaySuccess(PaySuccessMsg msg){
            //  支付成功调用方法


        OrderPayDTO payDTO = new OrderPayDTO();
        payDTO.setStatus(2);
        payDTO.setNumber(msg.getOrderNo());
           orderService.pay(payDTO,msg.getUserId());
        System.out.println("消息队列触发成功"+msg);
    }
}
