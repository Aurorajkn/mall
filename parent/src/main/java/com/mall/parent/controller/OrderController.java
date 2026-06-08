package com.mall.parent.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.config.SentinelConfig;
import com.mall.parent.entity.OmsCartItem;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.UmsAddress;
import com.mall.parent.entity.dto.OrderDetailDTO;
import com.mall.parent.service.OrderService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// 订单管理
@Slf4j
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 添加订单请求参数
    @Data
    public static class AddOrderRequest{
        private List<OmsCartItem> cartItems; // 购物车商品列表
        private BigDecimal totalAmount; // 订单总金额
        private BigDecimal payAmount; // 支付金额
        private UmsAddress address; // 收货地址
        private String note; // 订单备注
    }


    @SentinelResource(
            value = "orderResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @PostMapping("/add")
    public Result<OmsOrder> addOrder(@RequestBody AddOrderRequest request){
        // 1.接收地址,商品信息,request
        Long userId = UserContext.getUserId();
        OmsOrder order = orderService.addOrder(userId,request);
        return Result.success(order);
    }
    
    // 2.获取我的订单列表
    @SentinelResource(
            value = "orderResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @GetMapping("/list")
    public Result<List<OrderDetailDTO>> getOrderList(){
        Long userId = UserContext.getUserId();
        List<OrderDetailDTO> orderList = orderService.getOrderList(userId);
        return Result.success(orderList);
    }
    
    // 3.获取订单详情
    @SentinelResource(
            value = "orderResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @GetMapping("/detail/{orderId}")
    public Result<OrderDetailDTO> getOrderDetail(@PathVariable Long orderId){
        Long userId = UserContext.getUserId();
        OrderDetailDTO orderDetail = orderService.getOrderDetail(orderId, userId);
        return Result.success(orderDetail);
    }
    
    // 4.确认收货
    @SentinelResource(
            value = "orderResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @PostMapping("/confirm-receive/{orderId}")
    public Result<String> confirmReceive(@PathVariable Long orderId){
        log.info("确认收货,订单ID:{}",orderId);
        orderService.confirmReceive(orderId);
        return Result.success("确认收货成功");
    }


    @SentinelResource(
            value = "orderResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @GetMapping("/num")
    public Result<List<Map<Integer, Integer>>> getUserOrder(){
        log.info("获取用户订单数量");
        Long userId = UserContext.getUserId();
        // 开发环境下使用默认用户ID进行测试
        if (userId == null) {
            userId = 10L;
            log.warn("当前用户未登录，使用默认用户ID: {}", userId);
        }
        List<Map<Integer, Integer>> list =orderService.getUserOrderNum(userId);
        return Result.success(list);
    }
}
