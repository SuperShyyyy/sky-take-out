package com.sky.task;

import com.sky.aspect.AutoFillAspect;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j

public class MyTask {
    @Autowired
    private OrderMapper orderMapper;
    //下单后15分钟未支付  超时订单 取消订单 每分钟触发一次检查
    @Scheduled(cron = "0 0/1 * * * ?")
    public void processTimeoutOrder(){
        log.info("处理超时订单开始执行 {}" , LocalDateTime.now());
        List<Orders> orders = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT,LocalDateTime.now().plusMinutes(-15));
        if (orders != null){
            for (Orders order : orders){
                order.setStatus(Orders.CANCELLED);
                order.setCancelReason("订单超时");
                order.setCancelTime(LocalDateTime.now());
                orderMapper.update(order);
            }
        }
    }
    //每天凌晨一点完成当天的订单
    @Scheduled(cron = "0 0 1 * * ?")
    public void processCompletionOrder(){
        log.info("处理完成订单开始执行 {}" , LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> orders = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS,time);
        if (orders != null){
            for (Orders order : orders){
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
                log.info("处理完成订单成功 {}" , order);
            }
        }
    }
}
