package com.ttj.dubbo.domain.shop.po;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Shop implements Serializable {



    @TableId(type = IdType.AUTO)
    private Long id;
    private   String username;
    private  String password;
    private  String phone;
    private  String sex;
    private  String idNumber;
    private  Integer status;

    private  LocalDateTime createTime;
    private  LocalDateTime updateTime;



}
