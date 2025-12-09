package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("user-shop")
@RequestMapping("/user/shop")
@Slf4j
@Api(tags = "店铺相关接口")
public class ShopController {
   public static final String KEY = "SHOP_STATUS";
    @Autowired
    private RedisTemplate<String ,Integer> redisTemplate;
    @GetMapping("/status")
    @ApiOperation("user查询店铺营业状态")
    public Result getStatus(){
        Integer status = redisTemplate.opsForValue().get(KEY);
        status = (status == null) ? 0 : status; // 默认打烊
        log.info("查询店铺营业状态:{}", status == 1 ? "营业中":"打烊中");
        return Result.success(status);
    }
}
