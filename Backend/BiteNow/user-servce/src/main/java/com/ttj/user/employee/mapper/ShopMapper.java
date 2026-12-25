package com.ttj.user.employee.mapper;



import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttj.dubbo.domain.shop.dto.ShopDTO;
import com.ttj.dubbo.domain.shop.po.Shop;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ShopMapper  extends BaseMapper<Shop> {

    @Select("select * from shop where username=#{username} and password = #{password}")
     Shop getUser(ShopDTO shopDTO) ;

    @Insert("insert into shop(username,password,phone,sex,id_number,status,create_time,update_time) " +
            "values(#{username},#{password},#{phone},#{sex},#{idNumber},#{status},#{createTime},#{updateTime})")
    void addUser(Shop shopPo);
}
