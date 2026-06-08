package com.mall.parent.utils;

import com.mall.parent.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ消息发送工具类
 */
@Component
public class RabbitMQUtils {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送订单消息（用于订单超时处理）
     * @param orderId 订单ID
     */
    public void sendOrderMessage(String orderId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_ROUTING_KEY,
                orderId
        );
        System.out.println("发送订单消息: " + orderId);
    }

    /**
     * 发送秒杀请求消息
     * @param message 秒杀请求信息
     */
    public void sendSecKillMessage(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SEC_KILL_EXCHANGE,
                RabbitMQConfig.SEC_KILL_ROUTING_KEY,
                message
        );
        System.out.println("发送秒杀请求消息: " + message);
    }

    /**
     * 发送短信通知
     * @param message 短信内容
     */
    public void sendSmsMessage(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFY_EXCHANGE,
                RabbitMQConfig.SMS_ROUTING_KEY,
                message
        );
        System.out.println("发送短信通知: " + message);
    }

    /**
     * 发送邮件通知
     * @param message 邮件内容
     */
    public void sendEmailMessage(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFY_EXCHANGE,
                RabbitMQConfig.EMAIL_ROUTING_KEY,
                message
        );
        System.out.println("发送邮件通知: " + message);
    }

    /**
     * 发送推送消息
     * @param message 推送内容
     */
    public void sendPushMessage(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFY_EXCHANGE,
                RabbitMQConfig.PUSH_ROUTING_KEY,
                message
        );
        System.out.println("发送推送消息: " + message);
    }

    /**
     * 发送支付成功通知（同时发送短信、邮件、推送）
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param phone 手机号
     * @param email 邮箱
     */
    public void sendPaymentSuccessNotification(String orderId, String userId, String phone, String email) {
        // 发送短信
        sendSmsMessage("订单" + orderId + "支付成功，感谢您的购买！");
        
        // 发送邮件
        sendEmailMessage("订单" + orderId + "支付成功，详情请查看邮件内容。");
        
        // 发送推送
        sendPushMessage("用户" + userId + "，您的订单" + orderId + "支付成功！");
    }
}
