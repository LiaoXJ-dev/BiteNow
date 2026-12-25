package com.ttj.order.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.coupon.Coupon;
import com.ttj.dubbo.domain.coupon.vo.CouponVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {
    // 乐观锁扣库存
    @Update("UPDATE tb_coupon SET stock = stock - 1 WHERE id = #{couponId} AND stock > 0")
    int deductStock(@Param("couponId") Long couponId);



    List<CouponVO> selectCouponList();
}
