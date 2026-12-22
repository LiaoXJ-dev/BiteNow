package com.ttj.ai;


import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(scanBasePackages = "com.ttj.ai")
@EnableDubbo
public class AIApplication {
    public static void main(String[] args){
        SpringApplication.run(AIApplication.class,args);
    }
}
