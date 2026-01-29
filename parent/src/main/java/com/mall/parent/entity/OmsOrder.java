package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表
 */
@Data
@TableName("oms_order")
public class OmsOrder implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderSn; // 订单编号
    private Long userId;

    private BigDecimal totalAmount; // 订单总额
    private BigDecimal payAmount;   // 实付金额

    // 0->待付款；1->待发货；2->已发货；3->待评价；4->已完成；5->已取消
    private Integer status;
    // 收货人信息
    private String receiverName;
    private String receiverPhone;
    private String receiverDetailAddress;
    private String note; // 备注

    private LocalDateTime paymentTime; // 支付时间
    private LocalDateTime deliveryTime; // 发货时间
    private LocalDateTime receiveTime; // 收货时间
    private LocalDateTime createTime; // 创建时间
    
    private static final long serialVersionUID = 1L;
}