package com.ttj.order.trade.service;


import com.ttj.dubbo.service.DubboProvideTestService;
import org.apache.dubbo.config.annotation.DubboService;

@DubboService
public class DubboProvideTestServiceImpl implements DubboProvideTestService {


    @Override
    public String getUser() {
        return "我是provide传递过来的服务";
    }
}
