package com.mall.parent.service;

import com.mall.parent.entity.dto.EsProductSearchResultDTO;
import com.mall.parent.entity.es.EsProduct;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品ES操作服务
 */
public interface EsProductService {
    /**
     * 从数据库中导入所有商品到ES
     */
    int importAll();

    /**
     * 根据id删除商品
     */
    void delete(Long id);

    /**
     * 批量删除商品
     */
    void delete(List<Long> ids);

    /**
     * 根据id创建商品
     */
    EsProduct create(Long id);

    /**
     * 根据关键字搜索名称或副标题
     */
    Page<EsProduct> search(String keyword, Integer pageNum, Integer pageSize);

    /**
     * 根据关键字搜索名称、副标题或品牌
     */
    Page<EsProduct> search(String keyword, Long categoryId, Integer pageNum, Integer pageSize);

    /**
     * 高级搜索，支持多种条件筛选
     */
    Page<EsProduct> search(String keyword, Long categoryId, List<String> brands,
                           BigDecimal minPrice, BigDecimal maxPrice,
                           String sort, Integer pageNum, Integer pageSize);
    
    /**
     * 获取搜索结果DTO，包含商品列表和聚合信息
     */
    EsProductSearchResultDTO searchWithAggregations(String keyword, Long categoryId, List<String> brands,
                                                   BigDecimal minPrice, BigDecimal maxPrice,
                                                   String sort, Integer pageNum, Integer pageSize);
}
