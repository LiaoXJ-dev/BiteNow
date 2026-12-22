package com.ttj.dubbo.domain.coupon;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_user_coupon")
public class UserCoupon {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 优惠券id
     */
    private Long couponId;
    /**
     * 状态：0未使用，1已使用，2已过期
     */
    private Integer status;
    /**
     * 领取时间
     */
    private LocalDateTime createTime;
    /**
     * 使用时间
     */
    private LocalDateTime useTime;
    /**
     * 关联订单id
     */
    private Long orderId;
}
