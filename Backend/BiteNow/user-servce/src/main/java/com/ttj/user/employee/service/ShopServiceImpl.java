package com.ttj.user.employee.service;

import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttj.common.constant.MessageConstant;
import com.ttj.common.exception.AccountNotFoundException;
import com.ttj.common.exception.BadRequestException;
import com.ttj.user.config.JwtProperties;
import com.ttj.user.util.JwtTool;
import com.ttj.dubbo.domain.shop.dto.ShopDTO;
import com.ttj.dubbo.domain.shop.po.Shop;
import com.ttj.dubbo.service.ShopService;

import com.ttj.user.employee.mapper.ShopMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;



@DubboService
@RequiredArgsConstructor
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {


    @Autowired
    ShopMapper shopMapper;

    @Autowired
    JwtProperties jwtProperties;
    @Autowired
    JwtTool jwtTool;

    private final PasswordEncoder passwordEncoder;

    @Override
    public Shop login(ShopDTO shopDTO) {

        String username = shopDTO.getUsername();
        String password = shopDTO.getPassword();
        System.out.println(shopDTO+"文档数据");
        Shop shop = lambdaQuery().eq(Shop::getUsername,username).one();

        System.out.println(shop+"文档数据");
        Assert.notNull(shop,"用戶名錯誤");

        //  校验密码
        if (!passwordEncoder.matches(password,shop.getPassword())){
            throw new BadRequestException("用户名或密码错误");
        }

        //  账号不存在
        if (shop == null){
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //  生成token
        String token = jwtTool.createToken_Employee(shop.getId(),jwtProperties.getTokenTTL());


        return shop;
    }


    //  增加用户
    @Override
    public void addUser(Shop shopPo) {

        String rawPwd =   shopPo.getPassword();
        //  查询是否有该用户

        Shop shop = lambdaQuery().eq(Shop::getUsername,shopPo.getUsername()).one();
        //  加密
        if (shop ==null){
        String encodePwd = passwordEncoder.encode(rawPwd);
        shopPo.setPassword(encodePwd);
        shopMapper.addUser(shopPo);}

        else {
            Assert.isNull(shop, "账号已存在");
        }
    }
}
