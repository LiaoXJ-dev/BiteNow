package com.ttj.dubbo.domain.user.vo;

import lombok.Data;

@Data
public class UserVo {
    private String token;
    private Long userId;
    private String name;
    private Integer money;
    private String avatar;
}
