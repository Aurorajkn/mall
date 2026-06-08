package com.mall.parent.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.Result;
import com.mall.parent.config.SentinelConfig;
import com.mall.parent.entity.PmsProduct;
import com.mall.parent.entity.es.EsProduct;
import com.mall.parent.service.EsProductService;
import com.mall.parent.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

// 商品管理
@Slf4j
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private EsProductService esProductService;

    @SentinelResource(
            value = "productResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @GetMapping("/{id}")
    public Result<PmsProduct> getProductInfo(@PathVariable Long id){
        log.info("获取商品信息，id={}",id);
        PmsProduct product =productService.getProductInfo(id);
        return Result.success(product);
    }

    @SentinelResource(
            value = "productResource",
            blockHandler = "defaultBlockHandler",
            blockHandlerClass = SentinelConfig.class,
            fallback = "defaultFallback",
            fallbackClass = SentinelConfig.class
    )
    @GetMapping("/list")
    public Result<Page<PmsProduct>> getProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String brands,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword){
        log.info("获取商品列表，pageNum={}, pageSize={}, sort={}, categoryId={}, brands={}, minPrice={}, maxPrice={}, keyword={}", 
                pageNum, pageSize, sort, categoryId, brands, minPrice, maxPrice, keyword);
        if(pageNum<=0){
            pageNum =1;
        }
        if(pageSize<=0 || pageSize>100){
            pageSize =12;
        }
        
        // 处理品牌参数
        List<String> brandList = null;
        if (brands != null && !brands.isEmpty()) {
            brandList = Arrays.asList(brands.split(","));
        }
        
        // 使用ES搜索代替数据库查询
        org.springframework.data.domain.Page<EsProduct> esPage = esProductService.search(
                keyword, categoryId, brandList, minPrice, maxPrice, sort, pageNum, pageSize);
        
        // 将EsProduct转换为PmsProduct
        List<PmsProduct> productList = esPage.getContent().stream().map(esProduct -> {
            PmsProduct product = new PmsProduct();
            BeanUtils.copyProperties(esProduct, product);
            return product;
        }).collect(java.util.stream.Collectors.toList());
        
        // 构建MyBatis Plus的Page对象
        Page<PmsProduct> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setRecords(productList);
        resultPage.setTotal(esPage.getTotalElements());
        resultPage.setPages(esPage.getTotalPages());
        resultPage.setCurrent(esPage.getNumber() + 1);
        resultPage.setSize(esPage.getSize());
        resultPage.setSearchCount(true);
        
        return Result.success(resultPage);
    }
}
