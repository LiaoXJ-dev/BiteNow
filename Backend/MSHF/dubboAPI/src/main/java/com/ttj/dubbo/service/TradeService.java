package com.ttj.dubbo.service;


import com.ttj.dubbo.domain.trade.dto.PayDto;

public interface TradeService {
    void pay(PayDto payDto);

    void test();
}
