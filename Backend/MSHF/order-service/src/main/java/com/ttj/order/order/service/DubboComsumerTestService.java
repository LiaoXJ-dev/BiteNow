package com.ttj.order.order.service;

import com.ttj.dubbo.service.DubboProvideTestService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;


@Service
public class DubboComsumerTestService {



    @DubboReference
    private DubboProvideTestService dubboProvideTestService;

    public String getOrder(){
      String result =  dubboProvideTestService.getUser();
      return result;
    }
}
