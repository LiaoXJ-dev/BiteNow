package com.ttj.order.coupon.mapper;// UserCouponMapper
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.coupon.UserCoupon;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
}
