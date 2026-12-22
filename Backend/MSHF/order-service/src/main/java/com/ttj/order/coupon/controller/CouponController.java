package com.ttj.order.coupon.controller;

import com.ttj.common.result.Result;
import com.ttj.common.utils.UserContext;
import com.ttj.dubbo.domain.coupon.vo.CouponVO;
import com.ttj.dubbo.service.ICouponService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupon")
public class CouponController {

    @Autowired
    private ICouponService couponService;

    /**
     * 查询优惠券列表（普通券+秒杀券）
     */
    @GetMapping("/list")
    public Result<List<CouponVO>> listCoupon() {
        List<CouponVO> list = couponService.listCoupon();
        return Result.success(list);
    }

    // 你之前的秒杀领取接口保留
    @PostMapping("/seckill/{couponId}")
    public Result seckillCoupon(@PathVariable Long couponId) {
        Long userId = UserContext.getUser();
        Long userCouponId = couponService.seckillCoupon(couponId, userId);
        return Result.success(userCouponId);
    }
}
