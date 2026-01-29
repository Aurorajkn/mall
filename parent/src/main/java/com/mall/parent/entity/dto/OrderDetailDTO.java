package com.mall.parent.entity.dto;

import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.OmsOrderItem;
import lombok.Data;

import java.util.List;
@Data
public class OrderDetailDTO {

    private OmsOrder order;
    private List<OmsOrderItem> orderItems;
}
