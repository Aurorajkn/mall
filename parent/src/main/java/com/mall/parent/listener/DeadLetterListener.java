package com.mall.parent.listener;

import com.mall.parent.config.RabbitMQConfig;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.OmsOrderItem;
import com.mall.parent.service.OrderService;
import com.mall.parent.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 死信队列监听器 - 处理订单超时
 */
@Slf4j
@Component
public class DeadLetterListener {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    /**
     * 监听死信队列，处理超时订单
     * @param orderId 订单ID
     */
    @RabbitListener(queues = RabbitMQConfig.DEAD_LETTER_QUEUE)
    @Transactional(rollbackFor = Exception.class)
    public void handleTimeoutOrder(String orderId) {
        log.info("处理超时订单: {}", orderId);
        try {
            // 1. 查询订单详情
            OmsOrder order = orderService.getOrderById(Long.parseLong(orderId));
            if (order == null) {
                log.warn("订单不存在: {}", orderId);
                return;
            }

            // 2. 检查订单状态，只有待付款状态的订单才需要处理
            if (order.getStatus() != 0) {
                log.info("订单状态不是待付款，无需处理: {}, 状态: {}", orderId, order.getStatus());
                return;
            }

            // 3. 获取订单商品列表
            List<OmsOrderItem> orderItems = orderService.getOrderItemsByOrderId(Long.parseLong(orderId));
            if (orderItems.isEmpty()) {
                log.warn("订单无商品信息: {}", orderId);
                return;
            }

            // 4. 回滚库存
            for (OmsOrderItem item : orderItems) {
                productService.restoreStock(item.getProductId(), item.getProductQuantity());
                log.info("回滚库存: 商品ID={}, 数量={}", item.getProductId(), item.getProductQuantity());
            }

            // 5. 更新订单状态为已取消
            orderService.cancelOrder(Long.parseLong(orderId));
            log.info("订单已取消: {}", orderId);

        } catch (Exception e) {
            log.error("处理超时订单失败: {}", orderId, e);
            throw e; // 抛出异常，触发事务回滚
        }
    }
}
