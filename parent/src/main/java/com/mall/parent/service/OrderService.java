package com.mall.parent.service;

import com.mall.parent.controller.OrderController;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.OmsOrderItem;
import com.mall.parent.entity.dto.OrderDetailDTO;

import java.util.List;
import java.util.Map;

public interface OrderService {

    OmsOrder addOrder(Long userId, OrderController.AddOrderRequest request);

    List<OrderDetailDTO> getOrderList(Long userId);
    
    OrderDetailDTO getOrderDetail(Long orderId, Long userId);
    
    void confirmReceive(Long orderId);

    List<Map<Integer, Integer>> getUserOrderNum(Long userId);
    
    // 新增方法：根据ID获取订单
    OmsOrder getOrderById(Long orderId);
    
    // 新增方法：根据订单ID获取订单商品列表
    List<OmsOrderItem> getOrderItemsByOrderId(Long orderId);
    
    // 新增方法：取消订单
    void cancelOrder(Long orderId);
}