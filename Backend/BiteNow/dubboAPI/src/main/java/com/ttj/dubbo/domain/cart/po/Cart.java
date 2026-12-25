package com.ttj.dubbo.domain.cart.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("cart")
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long dishId;
    private Long id;
    private Long userId;
    private Long categoryid;
    private Integer num;
    /**
     * 商品标题
     */
    private String name;

    private String spec;

    private Integer price;

    private String image;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
