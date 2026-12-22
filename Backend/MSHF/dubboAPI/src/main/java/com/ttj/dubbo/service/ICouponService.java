package com.ttj.dubbo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.dubbo.domain.coupon.Coupon;
import com.ttj.dubbo.domain.coupon.vo.CouponVO;

import java.util.List;

public interface ICouponService extends IService<Coupon> {
    Long seckillCoupon(Long couponId, Long userId);
    List<CouponVO> listCoupon();
}
