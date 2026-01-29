package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单详情表
 */
@Data
@TableName("oms_order_item")
public class OmsOrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderSn;

    private Long productId;
    private String productPic;
    private String productName;
    private BigDecimal productPrice; // 购买时的单价
    private Integer productQuantity;
}