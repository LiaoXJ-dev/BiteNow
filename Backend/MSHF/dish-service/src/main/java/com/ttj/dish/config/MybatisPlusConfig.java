package com.ttj.dish.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 创建分页拦截器，指定数据库为 MySQL
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setOverflow(true);      // 如果请求页码超出最大页数，自动返回最后一页，而不是空数据
        pagination.setMaxLimit(1000L);     // 限制单页最多返回 1000 条，防止恶意一次性拉取海量数据
        interceptor.addInnerInterceptor(pagination);
        // ✅ 注释提醒：乐观锁、防全表更新插件，要在分页插件之前 add，分页放最后
        return interceptor;
    }
}
