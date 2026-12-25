package com.ttj.user;


import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


@ComponentScan(basePackages = {"com.ttj.user","com.ttj.common"})
@SpringBootApplication()
@EnableDubbo(scanBasePackages = {"com.ttj.employee","com.ttj.user"})
@EnableScheduling
public class MshfApplication {
    public static void main(String[] args){
        SpringApplication.run(MshfApplication.class,args);
    }
}
