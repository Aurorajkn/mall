package com.mall.parent.controller;

import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private OrderMapper orderMapper;

    // 创建支付订单
    @PostMapping("/create")
    public Result<String> createPayment(@RequestBody CreatePaymentRequest request) {
        log.info("创建支付订单，订单ID: {}", request.getOrderId());
        // 实际项目中应该调用支付网关创建支付订单
        // 这里简化处理，直接返回成功
        return Result.success("支付订单创建成功");
    }

    // 查询支付状态
    @GetMapping("/status/{orderSn}")
    public Result<PaymentStatusResponse> queryPaymentStatus(@PathVariable String orderSn) {
        log.info("查询支付状态，订单号: {}", orderSn);
        
        // 查询订单信息
        QueryWrapper<OmsOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_sn", orderSn);
        OmsOrder order = orderMapper.selectOne(queryWrapper);
        
        PaymentStatusResponse response = new PaymentStatusResponse();
        if (order != null) {
            response.setOrderSn(orderSn);
            response.setStatus(order.getStatus());
            response.setPayAmount(order.getPayAmount());
            response.setPaymentTime(order.getPaymentTime());
        }
        
        return Result.success(response);
    }

    // 模拟支付成功
    @PostMapping("/mock-success/{orderSn}")
    public Result<String> mockPaymentSuccess(@PathVariable String orderSn) {
        log.info("模拟支付成功，订单号: {}", orderSn);
        
        // 查询订单信息
        QueryWrapper<OmsOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_sn", orderSn);
        OmsOrder order = orderMapper.selectOne(queryWrapper);
        
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        // 更新订单状态为待发货
        order.setStatus(1);
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        return Result.success("支付成功");
    }

    // 创建支付订单请求参数
    public static class CreatePaymentRequest {
        private Long orderId;

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
    }

    // 支付状态响应
    public static class PaymentStatusResponse {
        private String orderSn;
        private Integer status;
        private java.math.BigDecimal payAmount;
        private LocalDateTime paymentTime;

        // Getters and Setters
        public String getOrderSn() {
            return orderSn;
        }

        public void setOrderSn(String orderSn) {
            this.orderSn = orderSn;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public java.math.BigDecimal getPayAmount() {
            return payAmount;
        }

        public void setPayAmount(java.math.BigDecimal payAmount) {
            this.payAmount = payAmount;
        }

        public LocalDateTime getPaymentTime() {
            return paymentTime;
        }

        public void setPaymentTime(LocalDateTime paymentTime) {
            this.paymentTime = paymentTime;
        }
    }
}
