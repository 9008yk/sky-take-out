package com.sky.task;

import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.mapper.OrdersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MyTask {
    @Autowired
    private OrdersMapper ordersMapper;

    @Scheduled(cron = "0 * * * * ? ")
    public void processOrderTimeout() {
        //到订单表里查询看看哪些订单处理未支付状态而且已经超时了
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> timeoutOrder = ordersMapper.getTimeoutOrder(Orders.PENDING_PAYMENT, time);
        if (timeoutOrder != null && timeoutOrder.size() > 0) {
            for (Orders order : timeoutOrder) {
                order.setStatus(Orders.CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason(MessageConstant.ORDER_TIMEOUT);
                ordersMapper.update(order);
            }
        }
    }

    @Scheduled(cron="0 0 1 * * ? ")
    public void processDeliveryOrder() {
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> timeoutOrder = ordersMapper.getTimeoutOrder(Orders.DELIVERY_IN_PROGRESS, time);
        if (timeoutOrder != null && timeoutOrder.size() > 0) {
            for (Orders order : timeoutOrder) {
                order.setStatus(Orders.COMPLETED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason(MessageConstant.ORDER_TIMEOUT);
                ordersMapper.update(order);
            }
    }
}
}
