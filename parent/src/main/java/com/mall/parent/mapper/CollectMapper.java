package com.mall.parent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.UmsCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户收藏Mapper接口
 */
@Mapper
public interface CollectMapper extends BaseMapper<UmsCollect> {
    
    /**
     * 获取用户收藏列表
     */
    IPage<UmsCollect> getCollectPage(Page<UmsCollect> page, @Param("userId") Long userId);
    
    /**
     * 检查商品是否已收藏
     */
    Integer checkProductCollected(@Param("userId") Long userId, @Param("productId") Long productId);
}