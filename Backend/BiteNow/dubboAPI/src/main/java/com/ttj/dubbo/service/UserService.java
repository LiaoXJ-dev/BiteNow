package com.ttj.dubbo.service;



import com.ttj.dubbo.domain.user.dto.Dto;
import com.ttj.dubbo.domain.user.po.User;

import java.math.BigDecimal;

public interface UserService {
        User wxLogin(Dto userLoginDTO);

    void pay(Long userId,BigDecimal moeny);


}
