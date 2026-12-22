package com.ttj.order;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = { "com.ttj.order","com.ttj.common","com.ttj.api"})
@EnableDubbo
@EnableFeignClients(basePackages = "com.ttj.api.client")
public class OrderApplication {
  public static  void main(String[] args){
      SpringApplication.run(OrderApplication.class,args);
  }
}
