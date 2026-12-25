package com.ttj.user.user.mapper;


import com.ttj.dubbo.domain.user.po.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Map;

@Mapper
public interface UserMapper {
    /**
     * 根据openid查询用户
     * @param openid
     * @return
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 插入数据
     * @param user
     */
    void insert(User user);

    @Select("select * from user where id = #{id}")
    User getById(Long userId);

    /**
     * 根据动态条件统计用户数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);


    @Update("update user set money = money - ${totalFee} where id = #{userId}")
    void pay(Long userId, BigDecimal totalFee);

    @Update("update user set last_login_time  = #{lastLoginTime} where id = #{id}")
    void updateUser(User user);

    @Update("update user set money =  money + #{money} where id = #{id}")
    void upDateMoney(Long id,Integer money);
}
