package com.ttj.dubbo.domain.coupon;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_coupon")
public class Coupon {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 商铺id
     */
    private Long shopId;
    /**
     * 优惠券标题
     */
    private String title;
    /**
     * 副标题
     */
    private String subTitle;
    /**
     * 使用规则描述
     */
    private String rules;
    /**
     * 抵扣金额，单位：分
     */
    private Integer discountValue;
    /**
     * 使用门槛，单位：分
     */
    private Integer minAmount;
    /**
     * 券类型：1普通券，2秒杀券
     */
    private Integer type;
    /**
     * 库存
     */
    private Integer stock;
    /**
     * 状态：1正常，0下架
     */
    private Integer status;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
