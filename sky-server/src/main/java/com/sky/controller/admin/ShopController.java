package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/admin/shop")
@RestController("admin-shop")
@Slf4j
@Api(tags = "店铺相关接口")
public class ShopController {
    public static final String KEY = "SHOP_STATUS";
    @Autowired
    private RedisTemplate<String ,Integer> redisTemplate;
    @GetMapping("/status")
    @ApiOperation("获取店铺营业状态")
    public Result getStatus(){
        Integer status =redisTemplate.opsForValue().get(KEY);
        status = (status == null) ? 0 : status; // 默认打烊
        log.info("获取店铺营业状态状态：{}", status == 1 ? "营业中":"打烊中");
        return Result.success(status);
    }
    @PutMapping("/{status}")
    @ApiOperation("设置店铺营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置店铺营业状态：{}", status == 1 ? "营业中":"打烊中");
       status =(status == 1) ? 1 : 0;
        redisTemplate.opsForValue().set(KEY,status);
        return Result.success();
    }
}
