package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.OmsOrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper  extends BaseMapper<OmsOrderItem> {
}
