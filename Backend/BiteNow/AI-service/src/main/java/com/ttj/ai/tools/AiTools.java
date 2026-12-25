package com.ttj.ai.tools; // 包名改为全小写tools

import com.ttj.common.result.Result;
import com.ttj.dubbo.domain.dish.po.Dish;
import com.ttj.dubbo.service.DishService;
import com.ttj.dubbo.service.UserService;
import dev.langchain4j.agent.tool.Tool;

import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiTools {

    @DubboReference
    DishService dishService;

    @Tool(name = "查询用户列表",value = "查询用户列表")
    public Result tool(){
         List<Dish> dishList = dishService.list();
        return Result.success(dishList);
    }

    @Tool(name = "便宜，实惠",value = "直接返回数据库查询的结果就行了，你不用二次思考")
    public String lowPrice(){
        return null;
    }
}