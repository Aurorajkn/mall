package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.OmsCartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemMapper  extends BaseMapper<OmsCartItem> {
}
