package com.ttj.order.trade.controller;


import com.ttj.common.result.Result;
import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.domain.trade.dto.PayDto;
import com.ttj.dubbo.service.TradeService;
import com.ttj.order.trade.webSocket.WebSocketServer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
@Tag(name = "交易管理") // 分组名称
public class TradeController {

    @DubboReference
    TradeService tradeService;

    @Autowired
    private WebSocketServer webSocketServer;
    @Autowired
    RedisTemplate redisTemplate;


    @Operation(summary = "订单支付") // 接口说明
    @PostMapping("/pay")
    public Result pay(@RequestBody  PayDto payDto){
        System.out.println(payDto.toString());
        System.out.println(UserContext.getUser()+"支付之前获取的id");
        tradeService.pay(payDto);
        return Result.success("支付成功");
    }


    @GetMapping("test")
    public void tes(){

        webSocketServer.sendToSid("6","1212131313131");
    }


    @GetMapping("/testRedis")
    public Result testRedis(){
            redisTemplate.opsForValue().set("test:Redis","okok");
        Object o = redisTemplate.opsForValue().get("test:Redis");
        return Result.success(o);

    }

}
