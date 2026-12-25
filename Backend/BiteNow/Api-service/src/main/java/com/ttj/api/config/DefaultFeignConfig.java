package com.ttj.api.config;

import com.ttj.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j

@EnableFeignClients(defaultConfiguration = DefaultFeignConfig.class)
public class DefaultFeignConfig {
    @Bean
    public RequestInterceptor userInfoRequestInterceptor(){
        log.info("✅ Feign用户信息拦截器Bean【userInfoRequestInterceptor】加载成功！");

        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate requestTemplate) {
                System.out.println("拦截器被触发了");
                Long userId = UserContext.getUser();
                if (userId != null){
                    requestTemplate.header("user-info",userId.toString());
                }
            }
        };
    }
}
