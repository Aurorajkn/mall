package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.OmsOrder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper  extends BaseMapper<OmsOrder> {
    List<Map<Integer, Integer>> getUserOrderStatusCount(Long userId);
}
