package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.mall.parent.entity.PmsCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper  extends BaseMapper<PmsCategory> {
}
