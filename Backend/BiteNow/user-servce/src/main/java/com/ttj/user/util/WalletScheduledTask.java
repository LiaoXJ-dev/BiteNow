package com.ttj.user.util;

import com.ttj.common.utils.UserContext;
import com.ttj.user.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WalletScheduledTask {

    private final UserMapper userMapper;



    /**
     * 每天凌晨 00:05 执行
     */
    @Scheduled(cron = "0 5 0 * * ?")
    public void addDailyBalance() {
         userMapper.upDateMoney(1L,100000);
    }
}
