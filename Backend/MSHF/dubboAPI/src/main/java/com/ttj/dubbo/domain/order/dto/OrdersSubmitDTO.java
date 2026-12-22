package com.ttj.dubbo.domain.order.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ttj.dubbo.domain.dish.dto.DishDTO;
import com.ttj.dubbo.domain.dish.po.Dish;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "orders", autoResultMap = true)
public class OrdersSubmitDTO implements Serializable {

    private String address;
    private BigDecimal price;
    private String remark;
    private List<DishDTO> dishList;
    private Integer payMethod ;

}
