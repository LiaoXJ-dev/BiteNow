package com.ttj.api.client;

import com.ttj.api.pojo.PayQuery;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient("user-service")
public interface UserClient {

    @PostMapping("/user/user/pay")
    public void pay(@RequestParam BigDecimal amount);

}
