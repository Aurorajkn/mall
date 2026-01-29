package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.UmsAddress;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AddressMapper  extends BaseMapper<UmsAddress> {
}
