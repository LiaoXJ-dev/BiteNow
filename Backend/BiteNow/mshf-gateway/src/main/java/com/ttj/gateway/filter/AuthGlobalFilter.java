package com.ttj.gateway.filter;

import com.ttj.common.exception.UnauthorizedException;
import com.ttj.gateway.config.AuthProperties;
import com.ttj.gateway.config.JwtPayloadInfo;
import com.ttj.gateway.util.JwtTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final AuthProperties authProperties;
    private final JwtTool jwtTool;

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        System.out.println("成功进入网关");
        ServerHttpRequest request = exchange.getRequest();

        // ========== 打印基础请求信息 ==========
        System.out.println("===== 完整请求信息 =====");
        System.out.println("请求路径：" + request.getPath());
        System.out.println("完整url：" + request.getURI());

        // 遍历打印所有请求头
        System.out.println("【全部请求头】");
        HttpHeaders headers1 = request.getHeaders();
        headers1.forEach((k, v) -> {
            System.out.println(k + " : " + v);
        });

        // 2. 判断是否需要做登录拦截
        if (isExclude(request.getPath().toString())) {
            return chain.filter(exchange);
        }

        // 3. 获取token
        String authHeader = null;
        List<String> headers = request.getHeaders().get("authorization");
        if (headers != null && !headers.isEmpty()) {
            authHeader = headers.get(0);
            System.out.println("原始Authorization头：" + authHeader);
        }

        // 处理 Bearer 前缀
        String token = null;
        if (authHeader != null) {
            if (authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            } else {
                token = authHeader;
            }
        }

        // 4. 校验并解析token，现在接收 JwtPayloadInfo 对象
        JwtPayloadInfo payloadInfo = null;
        try {
            payloadInfo = jwtTool.parseToken(token);
        } catch (UnauthorizedException e) {
            log.error("token校验失败：{}", e.getMessage());
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

        // 5. 传递两个请求头：user-info（id）、user-type（user / employee）
        Long userId = payloadInfo.getUserId();
        Long employeeId = payloadInfo.getEmployeeId();
        ServerWebExchange swe = exchange.mutate()
                .request(builder -> {
                            if (employeeId !=null){
                                builder
                                        .header("employee-info", employeeId.toString());
                            }
                            if (userId !=null){
                                builder
                                        .header("user-info", userId.toString());
                            }
                        }
                )
                .build();

        // 6.放行
        return chain.filter(swe);
    }

    private boolean isExclude(String path) {
        System.out.println(path + "我的请求路径");
        for (String pathPattern : authProperties.getExcludePaths()) {
            if (antPathMatcher.match(pathPattern, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
