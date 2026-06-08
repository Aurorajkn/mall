package com.mall.parent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.PmsProduct;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    PmsProduct getProductInfo(Long id);

    /**
     * 获取商品列表
     * @param page 分页对象
     * @param sort 排序方式
     * @param brands 品牌列表
     * @param minPrice 最小价格
     * @param maxPrice 最大价格
     * @param keyword 搜索关键词
     * @return 商品列表
     */
    List<PmsProduct> getProductList(Page<PmsProduct> page, String sort, List<String> brands, BigDecimal minPrice, BigDecimal maxPrice, String keyword);

    /**
     * 按分类获取商品列表
     * @param page 分页对象
     * @param sort 排序方式
     * @param categoryId 分类ID
     * @param brands 品牌列表
     * @param minPrice 最小价格
     * @param maxPrice 最大价格
     * @param keyword 搜索关键词
     * @return 商品列表
     */
    List<PmsProduct> getProductListByCategory(Page<PmsProduct> page, String sort, Long categoryId, List<String> brands, BigDecimal minPrice, BigDecimal maxPrice, String keyword);

    /**
     * 检查并扣减库存
     * @param productId 商品ID
     * @param quantity 购买数量
     * @return 是否成功
     */
    boolean checkAndReduceStock(Long productId, Integer quantity);

    /**
     * 更新商品信息（会清除缓存）
     * @param product 商品信息
     * @return 是否成功
     */
    boolean updateProduct(PmsProduct product);

    /**
     * 恢复库存
     * @param productId 商品ID
     * @param quantity 恢复数量
     */
    void restoreStock(Long productId, Integer quantity);

}
