package com.ttj.gateway.config;
import lombok.Data;
@Data
public class JwtPayloadInfo {
    private Long userId;
    private Long employeeId; // user / employee
}
