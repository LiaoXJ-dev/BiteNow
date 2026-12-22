package com.ttj.dubbo.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ttj.dubbo.domain.shop.dto.ShopDTO;
import com.ttj.dubbo.domain.shop.po.Shop;

public interface ShopService extends IService<Shop> {

     Shop login(ShopDTO shopDTO);

     void addUser(Shop shopPo);
}
