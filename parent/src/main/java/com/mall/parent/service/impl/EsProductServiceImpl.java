package com.mall.parent.service.impl;

import com.mall.parent.entity.PmsProduct;
import com.mall.parent.entity.dto.EsProductSearchResultDTO;
import com.mall.parent.entity.es.EsProduct;
import com.mall.parent.mapper.ProductMapper;
import com.mall.parent.mapper.es.EsProductRepository;
import com.mall.parent.service.EsProductService;
import com.mall.parent.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.index.query.TermsQueryBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.Stats;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.AggregationsContainer;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;

import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品ES操作服务实现类
 */
@Service
@Slf4j
public class EsProductServiceImpl implements EsProductService {

    @Autowired
    private EsProductRepository esProductRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Override
    public int importAll() {
        log.info("开始导入所有商品数据ES");
        List<PmsProduct> productList = productMapper.selectList(null);
        
        if (productList.isEmpty()) {
            log.warn("没有商品数据需要导入");
            return 0;
        }
        
        // 批量处理，每批1000条，提高导入性能
        int batchSize = 1000;
        int totalCount = 0;
        List<EsProduct> esProductBatch = new ArrayList<>();
        
        for (int i = 0; i < productList.size(); i++) {
            PmsProduct product = productList.get(i);
            EsProduct esProduct = new EsProduct();
            BeanUtils.copyProperties(product, esProduct);
            // 将LocalDateTime转换为String
            if (product.getCreateTime() != null) {
                esProduct.setCreateTime(product.getCreateTime().toString());
            }
            esProductBatch.add(esProduct);
            
            // 达到批次大小或最后一条，执行批量保存
            if (esProductBatch.size() >= batchSize || i == productList.size() - 1) {
                try {
                    esProductRepository.saveAll(esProductBatch);
                    totalCount += esProductBatch.size();
                    log.info("已导入 {} 条商品数据，总计: {}/{}", esProductBatch.size(), totalCount, productList.size());
                    esProductBatch.clear(); // 清空批次列表
                } catch (Exception e) {
                    log.error("批量导入ES失败，批次大小: {}", esProductBatch.size(), e);
                    throw new RuntimeException("ES数据导入失败: " + e.getMessage(), e);
                }
            }
        }
        
        log.info("ES数据导入完成，总计导入: {} 条", totalCount);
        return totalCount;
    }

    @Override
    public void delete(Long id) {
        log.info("开始删除商品ES数据");
        esProductRepository.deleteById(id);
    }

    @Override
    public void delete(List<Long> ids) {
        log.info("开始删除商品ES数据");
        if (ids != null && !ids.isEmpty()) {
            List<EsProduct> esProductList = new ArrayList<>();
            for (Long id : ids) {
                EsProduct esProduct = new EsProduct();
                esProduct.setId(id);
                esProductList.add(esProduct);
            }
            esProductRepository.deleteAll(esProductList);
        }
    }

    @Override
    public EsProduct create(Long id) {
        log.info("开始创建商品ES数据");
        try {
            PmsProduct product = productService.getProductInfo(id);
            EsProduct esProduct = new EsProduct();
            BeanUtils.copyProperties(product, esProduct);
            // 将LocalDateTime转换为String
            if (product.getCreateTime() != null) {
                esProduct.setCreateTime(product.getCreateTime().toString());
            }
            return esProductRepository.save(esProduct);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Page<EsProduct> search(String keyword, Integer pageNum, Integer pageSize) {
        log.info("开始搜索商品ES数据");
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        return searchWithBuilder(keyword, null, null, null, null, pageable);
    }

    @Override
    public Page<EsProduct> search(String keyword, Long categoryId, Integer pageNum, Integer pageSize) {
        log.info("开始搜索商品ES数据2");
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        return searchWithBuilder(keyword, categoryId, null, null, null, pageable);
    }

    @Override
    public Page<EsProduct> search(String keyword, Long categoryId, List<String> brands,
                                  BigDecimal minPrice, BigDecimal maxPrice,
                                  String sort, Integer pageNum, Integer pageSize) {
        log.info("开始搜索商品ES数据3");
        // 根据排序参数创建Pageable
        Pageable pageable = createPageable(pageNum, pageSize, sort);
        return searchWithBuilder(keyword, categoryId, brands, minPrice, maxPrice, pageable);
    }
    
    /**
     * 使用NativeSearchQueryBuilder构建搜索查询
     */
    private Page<EsProduct> searchWithBuilder(String keyword, Long categoryId, List<String> brands,
                                             BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.info("开始使用NativeSearchQueryBuilder构建搜索查询");
        NativeSearchQueryBuilder queryBuilder = new NativeSearchQueryBuilder();
        
        // 关键词搜索 - 使用multi-match查询，支持中文分词、同义词和拼音搜索
        if (keyword != null && !keyword.isEmpty()) {
            log.info("关键词搜索: {}", keyword);
            BoolQueryBuilder boolQuery = new BoolQueryBuilder();
            
            // 主查询：使用multi_match查询，对不同字段设置不同权重
            boolQuery.should(new org.elasticsearch.index.query.MultiMatchQueryBuilder(keyword, "name", "subTitle", "brand", "description")
                    .boost(3.0f)
                    .minimumShouldMatch("50%")
                    .tieBreaker(0.7f)
                    .type(org.elasticsearch.index.query.MultiMatchQueryBuilder.Type.BEST_FIELDS))
                    
                    // 添加拼音搜索支持
                    .should(new org.elasticsearch.index.query.MultiMatchQueryBuilder(keyword, "name.pinyin", "subTitle.pinyin", "brand.pinyin")
                    .boost(2.0f)
                    .minimumShouldMatch("50%")
                    .tieBreaker(0.7f)
                    .type(org.elasticsearch.index.query.MultiMatchQueryBuilder.Type.BEST_FIELDS))
                    
                    // 精确匹配名称，权重最高
                    .should(new org.elasticsearch.index.query.MatchQueryBuilder("name", keyword)
                    .boost(5.0f)
                    .operator(org.elasticsearch.index.query.Operator.AND));
            
            queryBuilder.withQuery(boolQuery);
        }
        
        // 分类筛选
        if (categoryId != null) {
            log.info("分类筛选: {}", categoryId);
            queryBuilder.withFilter(new TermQueryBuilder("categoryId", categoryId));
        }
        
        // 品牌筛选
        if (brands != null && !brands.isEmpty()) {
            log.info("品牌筛选: {}", brands);
            queryBuilder.withFilter(new TermsQueryBuilder("brand", brands));
        }
        
        // 价格区间筛选
        if (minPrice != null) {
            log.info("最低价格筛选: {}", minPrice);
            queryBuilder.withFilter(new RangeQueryBuilder("price").gte(minPrice));
        }
        if (maxPrice != null) {
            log.info("最高价格筛选: {}", maxPrice);
            queryBuilder.withFilter(new RangeQueryBuilder("price").lte(maxPrice));
        }
        
        // 上架状态筛选
        queryBuilder.withFilter(new TermQueryBuilder("publishStatus", 1));
        
        // 设置分页
        queryBuilder.withPageable(pageable);
        
        // 添加高亮显示
        HighlightBuilder highlightBuilder = new HighlightBuilder();
        highlightBuilder.preTags("<span style='color: red;'>")
                       .postTags("</span>")
                       .requireFieldMatch(false)
                       .field("name")
                       .field("subTitle")
                       .field("brand");
        queryBuilder.withHighlightBuilder(highlightBuilder);
        
        // 执行搜索
        NativeSearchQuery query = queryBuilder.build();
        SearchHits<EsProduct> searchHits = elasticsearchRestTemplate.search(query, EsProduct.class);
        
        List<EsProduct> esProductList = new ArrayList<>();
        for (SearchHit<EsProduct> searchHit : searchHits) {
            EsProduct esProduct = searchHit.getContent();
            
            // 应用高亮信息
            var highlightFields = searchHit.getHighlightFields();
            if (highlightFields != null) {
                // 处理名称高亮
                var nameHighlight = highlightFields.get("name");
                if (nameHighlight != null && !nameHighlight.isEmpty()) {
                    esProduct.setName(nameHighlight.get(0));
                }
                
                // 处理副标题高亮
                var subTitleHighlight = highlightFields.get("subTitle");
                if (subTitleHighlight != null && !subTitleHighlight.isEmpty()) {
                    esProduct.setSubTitle(subTitleHighlight.get(0));
                }
                
                // 处理品牌高亮
                var brandHighlight = highlightFields.get("brand");
                if (brandHighlight != null && !brandHighlight.isEmpty()) {
                    esProduct.setBrand(brandHighlight.get(0));
                }
            }
            
            esProductList.add(esProduct);
        }
        
        return new org.springframework.data.domain.PageImpl<>(esProductList, pageable, searchHits.getTotalHits());
    }
    
    /**
     * 根据排序参数创建Pageable
     */
    private Pageable createPageable(Integer pageNum, Integer pageSize, String sort) {
        log.info("根据排序参数创建Pageable");
        Pageable pageable;
        // 处理sort参数为null或空的情况，添加默认排序逻辑
        if (sort == null || sort.isEmpty()) {
            // 默认排序：首先按相关度（_score）降序，然后按销量降序，最后按价格升序
            pageable = PageRequest.of(pageNum - 1, pageSize, 
                org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Order.desc("_score"),
                    org.springframework.data.domain.Sort.Order.desc("sale"),
                    org.springframework.data.domain.Sort.Order.asc("price"),
                    org.springframework.data.domain.Sort.Order.desc("createTime")
                ));
        } else {
            switch (sort) {
                case "relevance":
                    // 按相关度排序
                    pageable = PageRequest.of(pageNum - 1, pageSize, 
                        org.springframework.data.domain.Sort.by("_score").descending());
                    break;
                case "sales_desc":
                    pageable = PageRequest.of(pageNum - 1, pageSize, 
                        org.springframework.data.domain.Sort.by("sale").descending());
                    break;
                case "price_asc":
                    pageable = PageRequest.of(pageNum - 1, pageSize, 
                        org.springframework.data.domain.Sort.by("price").ascending());
                    break;
                case "price_desc":
                    pageable = PageRequest.of(pageNum - 1, pageSize, 
                        org.springframework.data.domain.Sort.by("price").descending());
                    break;
                case "createTime_desc":
                    pageable = PageRequest.of(pageNum - 1, pageSize, 
                        org.springframework.data.domain.Sort.by("createTime").descending());
                    break;
                default:
                    // 默认排序：首先按相关度（_score）降序，然后按销量降序，最后按价格升序
                    pageable = PageRequest.of(pageNum - 1, pageSize
                    );
                    break;
            }
        }
        return pageable;
    }

    @Override
    public EsProductSearchResultDTO searchWithAggregations(String keyword, Long categoryId, List<String> brands,
                                                           BigDecimal minPrice, BigDecimal maxPrice,
                                                           String sort, Integer pageNum, Integer pageSize) {
        log.info("开始搜索商品ES数据4");
        // 1. 执行商品搜索
        Page<EsProduct> products = search(keyword, categoryId, brands, minPrice, maxPrice, sort, pageNum, pageSize);
        
        // 2. 使用ES聚合查询
        // 构建聚合查询
        NativeSearchQueryBuilder aggQueryBuilder = new NativeSearchQueryBuilder();
        
        // 复制主查询的筛选条件
        if (keyword != null && !keyword.isEmpty()) {
            BoolQueryBuilder boolQuery = new BoolQueryBuilder();
            boolQuery.should(new MatchQueryBuilder("name", keyword).boost(3.0f))
                   .should(new MatchQueryBuilder("subTitle", keyword).boost(2.0f))
                   .should(new MatchQueryBuilder("brand", keyword).boost(1.5f))
                   .should(new MatchQueryBuilder("description", keyword).boost(1.0f))
                   .minimumShouldMatch(1);
            aggQueryBuilder.withQuery(boolQuery);
        }
        
        if (categoryId != null) {
            aggQueryBuilder.withFilter(new TermQueryBuilder("categoryId", categoryId));
        }
        
        if (brands != null && !brands.isEmpty()) {
            aggQueryBuilder.withFilter(new TermsQueryBuilder("brand", brands));
        }
        
        if (minPrice != null) {
            aggQueryBuilder.withFilter(new RangeQueryBuilder("price").gte(minPrice));
        }
        if (maxPrice != null) {
            aggQueryBuilder.withFilter(new RangeQueryBuilder("price").lte(maxPrice));
        }
        
        aggQueryBuilder.withFilter(new TermQueryBuilder("publishStatus", 1));
        
        // 添加品牌聚合
        aggQueryBuilder.addAggregation(
            AggregationBuilders.terms("brand_agg")
                .field("brand.keyword")
                .size(100) // 设置足够大的size以获取所有品牌
        );
        
        // 添加分类聚合
        aggQueryBuilder.addAggregation(
            AggregationBuilders.terms("category_agg")
                .field("categoryId")
                .size(100)
        );
        
        // 添加价格统计聚合
        aggQueryBuilder.addAggregation(
            AggregationBuilders.stats("price_stats")
                .field("price")
        );
        
        // 执行聚合查询
        NativeSearchQuery aggQuery = aggQueryBuilder.build();
        SearchHits<EsProduct> aggSearchHits = elasticsearchRestTemplate.search(aggQuery, EsProduct.class);
        
        // 解析聚合结果
        List<String> distinctBrands = new ArrayList<>();
        List<EsProductSearchResultDTO.CategoryCountDTO> categoryCounts = new ArrayList<>();
        Double min = 0.0;
        Double max = 0.0;
        
        if (aggSearchHits.hasAggregations()) {
            AggregationsContainer<?> aggregationsContainer = aggSearchHits.getAggregations();
            if (aggregationsContainer != null) {
                Aggregations aggregations = (Aggregations) aggregationsContainer.aggregations();
                
                // 解析品牌聚合
                if (aggregations.get("brand_agg") != null) {
                    Terms brandTerms = aggregations.get("brand_agg");
                    for (Terms.Bucket bucket : brandTerms.getBuckets()) {
                        String brand = bucket.getKeyAsString();
                        if (brand != null && !brand.isEmpty()) {
                            distinctBrands.add(brand);
                        }
                    }
                }
                
                // 解析分类聚合
                if (aggregations.get("category_agg") != null) {
                    Terms categoryTerms = aggregations.get("category_agg");
                    for (Terms.Bucket bucket : categoryTerms.getBuckets()) {
                        Long categoryIdAgg = Long.parseLong(bucket.getKeyAsString());
                        long count = bucket.getDocCount();
                        categoryCounts.add(new EsProductSearchResultDTO.CategoryCountDTO(categoryIdAgg, count));
                    }
                }
                
                // 解析价格统计聚合
                if (aggregations.get("price_stats") != null) {
                    Stats priceStats = aggregations.get("price_stats");
                    min = priceStats.getMin();
                    max = priceStats.getMax();
                }
            }
        }
        
        // 如果ES聚合查询没有返回结果，回退到Java流处理
        if (distinctBrands.isEmpty()) {
            distinctBrands = products.getContent().stream()
                    .map(EsProduct::getBrand)
                    .filter(brand -> brand != null && !brand.isEmpty())
                    .distinct()
                    .collect(java.util.stream.Collectors.toList());
        }
        
        if (categoryCounts.isEmpty()) {
            categoryCounts = products.getContent().stream()
                    .collect(java.util.stream.Collectors.groupingBy(EsProduct::getCategoryId, java.util.stream.Collectors.counting()))
                    .entrySet().stream()
                    .map(entry -> new EsProductSearchResultDTO.CategoryCountDTO(entry.getKey(), entry.getValue()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        if (min == 0.0 && max == 0.0) {
            min = products.getContent().stream()
                    .map(EsProduct::getPrice)
                    .filter(price -> price != null)
                    .min(BigDecimal::compareTo)
                    .map(BigDecimal::doubleValue)
                    .orElse(0.0);
            
            max = products.getContent().stream()
                    .map(EsProduct::getPrice)
                    .filter(price -> price != null)
                    .max(BigDecimal::compareTo)
                    .map(BigDecimal::doubleValue)
                    .orElse(0.0);
        }
        
        EsProductSearchResultDTO.PriceRangeDTO priceRange = new EsProductSearchResultDTO.PriceRangeDTO(min, max);
        
        // 5. 构建并返回结果DTO
        return new EsProductSearchResultDTO(products, distinctBrands, categoryCounts, priceRange);
    }
}