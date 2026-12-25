package com.ttj.dish;


import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;


@SpringBootApplication(scanBasePackages ={"com.ttj.dish", "com.ttj.common", "com.ttj.dubbo"})
@EnableDubbo
@MapperScan("com.ttj.dish.**.mapper")
public class DishApplication {
    public static void main(String[] args){
        SpringApplication.run(DishApplication.class,args);
    }
}
