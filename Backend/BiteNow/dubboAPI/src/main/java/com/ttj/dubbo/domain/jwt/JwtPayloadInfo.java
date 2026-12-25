package com.ttj.dubbo.domain.jwt;

import lombok.Data;

@Data
public class JwtPayloadInfo {
    private Long id;
    private String type; // user / employee
}
