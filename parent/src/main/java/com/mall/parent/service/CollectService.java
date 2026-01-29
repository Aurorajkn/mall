package com.mall.parent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.UmsCollect;
import com.mall.parent.entity.PmsProduct;

import java.util.List;
import java.util.Map;

/**
 * 用户收藏服务接口
 */
public interface CollectService extends IService<UmsCollect> {
    
    /**
     * 收藏商品
     */
    void addCollect(Long productId);
    
    /**
     * 取消收藏
     */
    void deleteCollect(Long productId);
    
    /**
     * 获取用户收藏列表
     */
    Page<Map<String, Object>> getCollectList(Integer pageNum, Integer pageSize);
    
    /**
     * 检查商品是否已收藏
     */
    boolean isCollected(Long productId);
}