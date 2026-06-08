package com.mall.parent.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ配置类
 */
@Configuration
public class RabbitMQConfig {

    // 订单超时相关配置
    public static final String ORDER_EXCHANGE = "order.exchange";
    public static final String ORDER_QUEUE = "order.queue";
    public static final String ORDER_ROUTING_KEY = "order.create";
    
    // 死信队列配置
    public static final String DEAD_LETTER_EXCHANGE = "dead.letter.exchange";
    public static final String DEAD_LETTER_QUEUE = "dead.letter.queue";
    public static final String DEAD_LETTER_ROUTING_KEY = "order.timeout";
    
    // 秒杀队列配置
    public static final String SEC_KILL_EXCHANGE = "sec.kill.exchange";
    public static final String SEC_KILL_QUEUE = "sec.kill.queue";
    public static final String SEC_KILL_ROUTING_KEY = "sec.kill";
    
    // 通知队列配置
    public static final String NOTIFY_EXCHANGE = "notify.exchange";
    public static final String SMS_QUEUE = "sms.queue";
    public static final String EMAIL_QUEUE = "email.queue";
    public static final String PUSH_QUEUE = "push.queue";
    public static final String SMS_ROUTING_KEY = "notify.sms";
    public static final String EMAIL_ROUTING_KEY = "notify.email";
    public static final String PUSH_ROUTING_KEY = "notify.push";

    // 订单交换机
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }

    // 订单队列（带死信配置）
    @Bean
    public Queue orderQueue() {
        Map<String, Object> arguments = new HashMap<>();
        // 设置死信交换机
        arguments.put("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE);
        // 设置死信路由键
        arguments.put("x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY);
        // 设置队列消息过期时间（30分钟）
        arguments.put("x-message-ttl", 30 * 60 * 1000);
        return new Queue(ORDER_QUEUE, true, false, false, arguments);
    }

    // 绑定订单队列到交换机
    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(orderQueue()).to(orderExchange()).with(ORDER_ROUTING_KEY);
    }

    // 死信交换机
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    // 死信队列
    @Bean
    public Queue deadLetterQueue() {
        return new Queue(DEAD_LETTER_QUEUE, true);
    }

    // 绑定死信队列到死信交换机
    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DEAD_LETTER_ROUTING_KEY);
    }

    // 秒杀交换机
    @Bean
    public DirectExchange secKillExchange() {
        return new DirectExchange(SEC_KILL_EXCHANGE);
    }

    // 秒杀队列
    @Bean
    public Queue secKillQueue() {
        return new Queue(SEC_KILL_QUEUE, true);
    }

    // 绑定秒杀队列到交换机
    @Bean
    public Binding secKillBinding() {
        return BindingBuilder.bind(secKillQueue()).to(secKillExchange()).with(SEC_KILL_ROUTING_KEY);
    }

    // 通知交换机
    @Bean
    public TopicExchange notifyExchange() {
        return new TopicExchange(NOTIFY_EXCHANGE);
    }

    // 短信队列
    @Bean
    public Queue smsQueue() {
        return new Queue(SMS_QUEUE, true);
    }

    // 邮件队列
    @Bean
    public Queue emailQueue() {
        return new Queue(EMAIL_QUEUE, true);
    }

    // 推送队列
    @Bean
    public Queue pushQueue() {
        return new Queue(PUSH_QUEUE, true);
    }

    // 绑定短信队列
    @Bean
    public Binding smsBinding() {
        return BindingBuilder.bind(smsQueue()).to(notifyExchange()).with(SMS_ROUTING_KEY);
    }

    // 绑定邮件队列
    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue()).to(notifyExchange()).with(EMAIL_ROUTING_KEY);
    }

    // 绑定推送队列
    @Bean
    public Binding pushBinding() {
        return BindingBuilder.bind(pushQueue()).to(notifyExchange()).with(PUSH_ROUTING_KEY);
    }
}
