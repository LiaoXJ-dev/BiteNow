package com.ttj.common.config;


import com.ttj.common.interceptors.UserInfoInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
@ConditionalOnClass(DispatcherServlet.class)
public class MvcConfig  implements WebMvcConfigurer {

    // 定义放行路径（根据你自己业务修改）
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/upload/**",       // 上传资源放行
            "/login",           // 登录接口
            "/register",        // 注册接口
            "/doc.html",        // knife4j 文档
            "/webjars/**",
            "/swagger-resources/**",
            "/v3/api-docs/**",
            "/favicon.ico"
    );

    // 新增构造器
    public MvcConfig(){
        System.out.println("===== MvcConfig 已经被Spring实例化加载成功 =====");
    }
    //  没写就是默认拦截任何路径

    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(new UserInfoInterceptor());
    }
    public void addResourceHandlers(ResourceHandlerRegistry registry){
        // 访问路径
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:///D:/upload/");
    }
}
