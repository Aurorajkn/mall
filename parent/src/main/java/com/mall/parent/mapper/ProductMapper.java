package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.PmsProduct;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper  extends BaseMapper<PmsProduct> {
}
