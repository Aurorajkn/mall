package com.mall.parent.listener;

import com.mall.parent.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 秒杀队列监听器 - 处理秒杀请求
 */
@Component
public class SecKillListener {

    /**
     * 监听秒杀队列，处理秒杀请求
     * @param message 秒杀请求消息（包含用户ID、商品ID、数量等信息）
     */
    @RabbitListener(queues = RabbitMQConfig.SEC_KILL_QUEUE)
    public void handleSecKillRequest(String message) {
        System.out.println("处理秒杀请求: " + message);
        // 1. 解析秒杀请求信息
        // 2. 检查库存
        // 3. 扣减库存
        // 4. 创建订单
        // 5. 发送通知
    }
}
