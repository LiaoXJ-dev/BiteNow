package com.ttj.user;


import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;


@ComponentScan(basePackages = {"com.ttj.user","com.ttj.common"})
@SpringBootApplication()
@EnableDubbo(scanBasePackages = {"com.ttj.employee","com.ttj.user"})
public class MshfApplication {
    public static void main(String[] args){
        SpringApplication.run(MshfApplication.class,args);
    }
}
