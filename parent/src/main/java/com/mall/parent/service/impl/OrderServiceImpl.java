package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.BusinessException;
import com.mall.parent.config.RabbitMQConfig;
import com.mall.parent.controller.OrderController;
import com.mall.parent.entity.OmsCartItem;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.OmsOrderItem;
import com.mall.parent.entity.UmsAddress;
import com.mall.parent.entity.dto.OrderDetailDTO;
import com.mall.parent.mapper.CartItemMapper;
import com.mall.parent.mapper.OrderItemMapper;
import com.mall.parent.mapper.OrderMapper;
import com.mall.parent.service.OrderService;
import com.mall.parent.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    // 创建订单
    // 参数校验在事务外执行，避免无效事务占用连接
    public OmsOrder addOrder(Long userId, OrderController.AddOrderRequest request) {
        // 1. 参数校验（在事务外执行，避免无效事务）
        validateOrderRequest(userId, request);
        
        // 2. 执行事务操作
        return executeAddOrder(userId, request);
    }
    
    /**
     * 参数校验方法（事务外执行）
     */
    private void validateOrderRequest(Long userId, OrderController.AddOrderRequest request) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (request == null || request.getAddress() == null) {
            throw new BusinessException("请求参数或地址信息不能为空");
        }
        if (request.getCartItems() == null || request.getCartItems().isEmpty()) {
            throw new BusinessException("购物车商品不能为空");
        }
    }
    
    /**
     * 执行创建订单的事务操作
     * 明确回滚策略：所有异常都回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public OmsOrder executeAddOrder(Long userId, OrderController.AddOrderRequest request) {
        try {
            // 1. 检查并扣减库存（在创建订单前检查，避免无效订单）
            for (OmsCartItem cartItem : request.getCartItems()) {
                productService.checkAndReduceStock(cartItem.getProductId(), cartItem.getQuantity());
            }
            
            // 2. 创建订单主记录
            OmsOrder order = new OmsOrder();
            order.setUserId(userId);
            String orderSn = UUID.randomUUID().toString().replace("-", "");
            order.setOrderSn(orderSn);
            order.setTotalAmount(request.getTotalAmount());
            order.setPayAmount(request.getPayAmount());
            order.setStatus(0); // 待付款
            
            // 3. 设置收货地址信息
            UmsAddress address = request.getAddress();
            order.setReceiverName(address.getName());
            order.setReceiverPhone(address.getPhone());
            order.setReceiverDetailAddress(address.getProvince() + address.getCity() + address.getRegion() + address.getDetailAddress());
            order.setNote(request.getNote());
            order.setCreateTime(LocalDateTime.now());
            
            // 4. 插入订单主记录
            orderMapper.insert(order);
            Long orderId = order.getId();
            
            // 5. 批量插入订单详情记录（优化性能）
            List<OmsOrderItem> orderItems = new ArrayList<>();
            List<Long> cartItemIds = new ArrayList<>();
            for (OmsCartItem cartItem : request.getCartItems()) {
                OmsOrderItem orderItem = new OmsOrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setOrderSn(orderSn);
                orderItem.setProductId(cartItem.getProductId());
                orderItem.setProductPic(cartItem.getProductPic());
                orderItem.setProductName(cartItem.getProductName());
                orderItem.setProductPrice(cartItem.getProductPrice());
                orderItem.setProductQuantity(cartItem.getQuantity());
                orderItems.add(orderItem);
                cartItemIds.add(cartItem.getId());
            }
            // 批量插入订单项
            for (OmsOrderItem orderItem : orderItems) {
                orderItemMapper.insert(orderItem);
            }
            
            // 6. 批量删除购物车中已提交的商品
            if (!cartItemIds.isEmpty()) {
                cartItemMapper.deleteBatchIds(cartItemIds);
            }
            
            log.info("订单创建成功，订单ID: {}, 订单号: {}, 用户ID: {}", orderId, orderSn, userId);
            
            // 发送订单ID到RabbitMQ队列，用于处理超时订单
            rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_ROUTING_KEY, orderId.toString());
            log.info("订单ID已发送到RabbitMQ队列，订单ID: {}", orderId);
            
            return order;
        } catch (BusinessException e) {
            // 业务异常直接抛出，会触发回滚
            log.error("创建订单业务异常，用户ID: {}, 错误: {}", userId, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常包装后抛出，会触发回滚
            log.error("创建订单系统异常，用户ID: {}, 请求参数: {}", userId, request, e);
            throw new BusinessException("创建订单失败: " + e.getMessage(), e);
        }
    }

    @Override
    // 获取用户订单列表
    public List<OrderDetailDTO> getOrderList(Long userId) {
        // 1. 参数校验
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        
        // 2. 查询用户的所有订单
        QueryWrapper<OmsOrder> orderQuery = new QueryWrapper<>();
        orderQuery.eq("user_id", userId)
                 .orderByDesc("create_time"); // 按创建时间倒序
        List<OmsOrder> orderList = orderMapper.selectList(orderQuery);
        
        if (orderList.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 3. 批量查询所有订单的订单项（解决N+1查询问题）
        List<Long> orderIds = new ArrayList<>();
        for (OmsOrder order : orderList) {
            orderIds.add(order.getId());
        }
        
        // 一次性查询所有订单项
        QueryWrapper<OmsOrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.in("order_id", orderIds);
        List<OmsOrderItem> allOrderItems = orderItemMapper.selectList(itemQuery);
        
        // 4. 将订单项按订单ID分组
        java.util.Map<Long, List<OmsOrderItem>> orderItemsMap = new java.util.HashMap<>();
        for (OmsOrderItem item : allOrderItems) {
            orderItemsMap.computeIfAbsent(item.getOrderId(), k -> new ArrayList<>()).add(item);
        }
        
        // 5. 组装订单详情DTO列表
        List<OrderDetailDTO> result = new ArrayList<>();
        for (OmsOrder order : orderList) {
            OrderDetailDTO dto = new OrderDetailDTO();
            dto.setOrder(order);
            // 从Map中获取该订单的订单项，如果没有则返回空列表
            dto.setOrderItems(orderItemsMap.getOrDefault(order.getId(), new ArrayList<>()));
            result.add(dto);
        }
        
        log.info("获取订单列表成功，用户ID: {}, 订单数量: {}", userId, result.size());
        return result;
    }
    
    @Override
    // 获取订单详情
    public OrderDetailDTO getOrderDetail(Long orderId, Long userId) {
        // 1. 参数校验
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        
        // 2. 查询订单主记录
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 3. 验证订单是否属于当前用户（权限验证）
        if (!order.getUserId().equals(userId)) {
            log.warn("用户尝试访问他人订单，用户ID: {}, 订单ID: {}, 订单所属用户ID: {}", 
                userId, orderId, order.getUserId());
            throw new BusinessException("无权访问该订单");
        }
        
        // 4. 组装订单详情DTO
        OrderDetailDTO dto = new OrderDetailDTO();
        dto.setOrder(order);
        
        // 5. 查询该订单的所有详情
        QueryWrapper<OmsOrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.eq("order_id", orderId);
        List<OmsOrderItem> orderItems = orderItemMapper.selectList(itemQuery);
        dto.setOrderItems(orderItems);
        
        log.info("获取订单详情成功，订单ID: {}, 用户ID: {}", orderId, userId);
        return dto;
    }
    
    @Override
    // 确认收货
    // 参数校验在事务外执行
    public void confirmReceive(Long orderId) {
        // 1. 参数校验（在事务外执行）
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        
        // 2. 执行事务操作
        executeConfirmReceive(orderId);
    }
    
    /**
     * 执行确认收货的事务操作
     * 明确回滚策略：所有异常都回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public void executeConfirmReceive(Long orderId) {
        // 1. 查询订单是否存在
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 2. 检查订单状态是否为已发货（status=2）
        if (order.getStatus() != 2) {
            throw new BusinessException("只有已发货的订单才能确认收货");
        }
        
        // 3. 更新订单状态为待评价（status=3）
        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        
        // 4. 更新订单
        int updateCount = orderMapper.updateById(order);
        if (updateCount == 0) {
            log.warn("确认收货更新失败，订单ID: {}, 可能已被其他操作修改", orderId);
            throw new BusinessException("订单状态更新失败，请刷新后重试");
        }
        
        log.info("确认收货成功，订单ID: {}, 订单号: {}", orderId, order.getOrderSn());
    }

    @Override
    public List<Map<Integer, Integer>> getUserOrderNum(Long userId) {
        // 查询待付款和待收货的订单数量
        if (userId == null){
            throw new BusinessException("用户ID不能为空");
        }
        return orderMapper.getUserOrderStatusCount(userId);
    }

    @Override
    public OmsOrder getOrderById(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        return orderMapper.selectById(orderId);
    }

    @Override
    public List<OmsOrderItem> getOrderItemsByOrderId(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<OmsOrderItem> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        return orderItemMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        // 只有待付款状态的订单可以取消
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待付款的订单可以取消");
        }
        // 更新订单状态为已取消（状态5）
        order.setStatus(5);
        orderMapper.updateById(order);
        log.info("订单已取消，订单ID: {}", orderId);
    }
}
