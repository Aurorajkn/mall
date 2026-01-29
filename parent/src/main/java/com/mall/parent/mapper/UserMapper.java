package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.parent.entity.UmsUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper  extends BaseMapper<UmsUser> {

    List<Map<Integer, Integer>> getUserOrderStatusCount(Long userId);
}
