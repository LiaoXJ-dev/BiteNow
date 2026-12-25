package com.ttj.order.coupon.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.coupon.Coupon;
import com.ttj.dubbo.domain.coupon.UserCoupon;
import com.ttj.dubbo.domain.coupon.vo.CouponVO;
import com.ttj.dubbo.service.ICouponService;
import com.ttj.order.coupon.mapper.CouponMapper;
import com.ttj.order.coupon.mapper.UserCouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Override
    public List<CouponVO> listCoupon() {
        return couponMapper.selectCouponList();
    }
    @Override
    @Transactional
    public Long seckillCoupon(Long couponId, Long userId) {
        // 1. 查询优惠券
        Coupon coupon = getById(couponId);


        if (coupon == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不存在或已下架");
        }

        // 2. 秒杀券：乐观锁扣库存
        if (coupon.getType() == 1) {
            System.out.println("我的coupon"+coupon);
            int row = baseMapper.deductStock(couponId);
            if (row == 0) {
                // 库存不足
                throw new RuntimeException("库存不足");
            }
        }
        // 3. 新增用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        System.out.println("我的用户优惠劵"+userCoupon.toString());
        try {
            userCouponMapper.insert(userCoupon);
        } catch (DuplicateKeyException e) {
            // 唯一索引冲突：用户已经领过
            throw new RuntimeException("您已经领取过该优惠券");
        }
        return userCoupon.getId();
    }
}
