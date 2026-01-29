package com.mall.parent.service;

import com.mall.parent.controller.OrderController;
import com.mall.parent.entity.dto.OrderDetailDTO;

import java.util.List;
import java.util.Map;

public interface OrderService {

    com.mall.parent.entity.OmsOrder addOrder(Long userId, OrderController.AddOrderRequest request);

    List<OrderDetailDTO> getOrderList(Long userId);
    
    OrderDetailDTO getOrderDetail(Long orderId, Long userId);
    
    void confirmReceive(Long orderId);

    List<Map<Integer, Integer>> getUserOrderNum(Long userId);
}