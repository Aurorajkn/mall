package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.UserContext;
import com.mall.parent.entity.UmsCollect;
import com.mall.parent.entity.PmsProduct;
import com.mall.parent.mapper.CollectMapper;
import com.mall.parent.service.CollectService;
import com.mall.parent.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户收藏服务实现类
 */
@Service
public class CollectServiceImpl extends ServiceImpl<CollectMapper, UmsCollect> implements CollectService {

    @Autowired
    private ProductService productService;
    
    /**
     * 收藏商品
     */
    @Override
    public void addCollect(Long productId) {
        // 检查商品是否存在
        PmsProduct product = productService.getProductInfo(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查是否已收藏
        Long userId = UserContext.getUserId();
        Integer count = baseMapper.checkProductCollected(userId, productId);
        if (count > 0) {
            throw new RuntimeException("该商品已在收藏夹中");
        }
        
        // 添加收藏
        UmsCollect collect = new UmsCollect();
        collect.setUserId(userId);
        collect.setProductId(productId);
        collect.setCreateTime(LocalDateTime.now());
        save(collect);
    }
    
    /**
     * 取消收藏
     */
    @Override
    public void deleteCollect(Long productId) {
        Long userId = UserContext.getUserId();
        // 删除用户对该商品的收藏
        Map<String, Object> queryMap = new HashMap<>();
        queryMap.put("user_id", userId);
        queryMap.put("product_id", productId);
        removeByMap(queryMap);
    }
    
    /**
     * 获取用户收藏列表
     */
    @Override
    public Page<Map<String, Object>> getCollectList(Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<UmsCollect> collectPage = new Page<>(pageNum, pageSize);
        Long userId = UserContext.getUserId();
        
        // 获取收藏列表
        IPage<UmsCollect> resultPage = baseMapper.getCollectPage(collectPage, userId);
        
        // 转换为包含商品信息的结果
        Page<Map<String, Object>> returnPage = new Page<>();
        returnPage.setTotal(resultPage.getTotal());
        returnPage.setCurrent(resultPage.getCurrent());
        returnPage.setSize(resultPage.getSize());
        
        // 获取所有收藏的商品ID
        List<Long> productIds = resultPage.getRecords().stream()
                .map(UmsCollect::getProductId)
                .collect(Collectors.toList());
        
        // 批量获取商品信息
        Map<Long, PmsProduct> productMap = new HashMap<>();
        for (Long productId : productIds) {
            PmsProduct product = productService.getProductInfo(productId);
            if (product != null) {
                productMap.put(productId, product);
            }
        }
        
        // 组装返回数据
        List<Map<String, Object>> collectList = resultPage.getRecords().stream().map(collect -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", collect.getId());
            item.put("productId", collect.getProductId());
            item.put("createTime", collect.getCreateTime());
            
            // 添加商品信息
            PmsProduct product = productMap.get(collect.getProductId());
            if (product != null) {
                item.put("name", product.getName());
                item.put("pic", product.getPic());
                item.put("price", product.getPrice());
                item.put("sale", product.getSale());
            }
            
            return item;
        }).collect(Collectors.toList());
        
        returnPage.setRecords(collectList);
        return returnPage;
    }
    
    /**
     * 检查商品是否已收藏
     */
    @Override
    public boolean isCollected(Long productId) {
        Long userId = UserContext.getUserId();
        Integer count = baseMapper.checkProductCollected(userId, productId);
        return count > 0;
    }
}