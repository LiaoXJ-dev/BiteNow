package com.ttj.user.util;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import com.ttj.common.exception.UnauthorizedException;
import com.ttj.dubbo.domain.jwt.JwtPayloadInfo;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.time.Duration;
import java.util.Date;

@Component
public class JwtTool {
    private final JWTSigner jwtSigner;

    public JwtTool(KeyPair keyPair) {
        this.jwtSigner = JWTSignerUtil.createSigner("rs256", keyPair);
    }

    /**
     * 创建普通用户 access-token
     *
     * @param userId 用户id
     * @param ttl 有效期
     * @return token
     */
    public String createToken_User(Long userId, Duration ttl) {
        return JWT.create()
                .setPayload("user", userId)
                .setExpiresAt(new Date(System.currentTimeMillis() + ttl.toMillis()))
                .setSigner(jwtSigner)
                .sign();
    }

    /**
     * 创建员工 access-token
     *
     * @param userId 员工id
     * @param ttl 有效期
     * @return token
     */
    public String createToken_Employee(Long userId, Duration ttl) {
        return JWT.create()
                .setPayload("employee", userId)
                .setExpiresAt(new Date(System.currentTimeMillis() + ttl.toMillis()))
                .setSigner(jwtSigner)
                .sign();
    }

    /**
     * 解析token，自动区分 user / employee
     * @param token jwt字符串
     * @return 封装好的id和类型
     */
    public JwtPayloadInfo parseToken(String token) {
        // 1.校验token是否为空
        if (token == null) {
            throw new UnauthorizedException("未登录");
        }
        // 2.校验并解析jwt
        JWT jwt;
        try {
            jwt = JWT.of(token).setSigner(jwtSigner);
        } catch (Exception e) {
            throw new UnauthorizedException("无效的token", e);
        }
        // 签名校验
        if (!jwt.verify()) {
            throw new UnauthorizedException("无效的token");
        }
        // 过期校验
        try {
            JWTValidator.of(jwt).validateDate();
        } catch (ValidateException e) {
            throw new UnauthorizedException("token已经过期");
        }

        // 同时尝试取两种key
        Object userObj = jwt.getPayload("user");
        Object empObj = jwt.getPayload("employee");

        JwtPayloadInfo info = new JwtPayloadInfo();
        if (userObj != null) {
            info.setId(Long.valueOf(userObj.toString()));
            info.setType("user");
        } else if (empObj != null) {
            info.setId(Long.valueOf(empObj.toString()));
            info.setType("employee");
        } else {
            // 两个key都不存在
            throw new UnauthorizedException("无效的token");
        }
        return info;
    }
}
