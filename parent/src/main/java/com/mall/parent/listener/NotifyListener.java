package com.mall.parent.listener;

import com.mall.parent.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 通知队列监听器 - 处理各种通知
 */
@Component
public class NotifyListener {

    /**
     * 监听短信队列，发送短信
     * @param message 短信消息（包含手机号、内容等信息）
     */
    @RabbitListener(queues = RabbitMQConfig.SMS_QUEUE)
    public void sendSms(String message) {
        System.out.println("发送短信: " + message);
        // 调用短信服务发送短信
    }

    /**
     * 监听邮件队列，发送邮件
     * @param message 邮件消息（包含邮箱、主题、内容等信息）
     */
    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void sendEmail(String message) {
        System.out.println("发送邮件: " + message);
        // 调用邮件服务发送邮件
    }

    /**
     * 监听推送队列，发送推送消息
     * @param message 推送消息（包含用户ID、内容等信息）
     */
    @RabbitListener(queues = RabbitMQConfig.PUSH_QUEUE)
    public void sendPush(String message) {
        System.out.println("发送推送消息: " + message);
        // 调用推送服务发送消息
    }
}
