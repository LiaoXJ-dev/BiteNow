package com.ttj.dubbo.domain.order.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_order_statistics")
public class OrderStatistics {

    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 统计日期（yyyy-MM-dd），按天统计
     */
    private LocalDate statDate;

    /**
     * 统计小时，可选，用于小时报表
     */
    private Integer statHour;

    /**
     * 订单总数量（所有下单）
     */
    private Integer totalOrderCount;

    /**
     * 有效订单数：支付成功的订单
     */
    private Integer validOrderCount;

    /**
     * 取消订单数（超时未支付、手动取消）
     */
    private Integer cancelOrderCount;

    /**
     * 退款订单数量
     */
    private Integer refundOrderCount;

    /**
     * 订单总金额（下单总额，未扣退款）
     */
    private BigDecimal totalAmount;

    /**
     * 有效成交金额（支付成功金额）
     */
    private BigDecimal validAmount;

    /**
     * 退款总金额
     */
    private BigDecimal refundAmount;

    /**
     * 实际到账金额（valid_amount - refund_amount）
     */
    private BigDecimal payAmount;

    /**
     * 当日下单新用户数
     */
    private Integer newUserCount;

    /**
     * 客单价 = 有效金额 / 有效订单数（也可以前端算）
     */
    private BigDecimal avgOrderPrice;

    /**
     * 这条统计记录生成时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
