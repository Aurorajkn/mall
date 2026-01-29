package com.mall.parent.controller;

import com.mall.parent.common.Result;
import com.mall.parent.entity.dto.EsProductSearchResultDTO;
import com.mall.parent.entity.es.EsProduct;
import com.mall.parent.service.EsProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品搜索ES控制器
 */
@Slf4j
@RestController
@RequestMapping("/esProduct")
public class EsProductController {

    @Autowired
    private EsProductService esProductService;

    /**
     * 从数据库导入所有商品到ES
     */
    @GetMapping("/importAll")
    public Result<Integer> importAllList() {
        int count = esProductService.importAll();
        return Result.success(count);
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public Result<Page<EsProduct>> search(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long categoryId,
                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("搜索商品ES");
        Page<EsProduct> esProductPage = esProductService.search(keyword, categoryId, pageNum, pageSize);
        return Result.success(esProductPage);
    }

    /**
     * 高级搜索商品
     */
    @GetMapping("/search/advanced")
    public Result<Page<EsProduct>> advancedSearch(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) List<String> brands,
                                                 @RequestParam(required = false) BigDecimal minPrice,
                                                 @RequestParam(required = false) BigDecimal maxPrice,
                                                 @RequestParam(required = false) String sort,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("高级搜索商品ES");
        Page<EsProduct> esProductPage = esProductService.search(keyword, categoryId, brands, minPrice, maxPrice, sort, pageNum, pageSize);
        return Result.success(esProductPage);
    }
    
    /**
     * 搜索商品并返回聚合信息
     */
    @GetMapping("/search/withAggregations")
    public Result<EsProductSearchResultDTO> searchWithAggregations(@RequestParam(required = false) String keyword,
                                                                 @RequestParam(required = false) Long categoryId,
                                                                 @RequestParam(required = false) List<String> brands,
                                                                 @RequestParam(required = false) BigDecimal minPrice,
                                                                 @RequestParam(required = false) BigDecimal maxPrice,
                                                                 @RequestParam(required = false) String sort,
                                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("搜索商品并返回聚合信息ES");
        EsProductSearchResultDTO resultDTO = esProductService.searchWithAggregations(keyword, categoryId, brands, minPrice, maxPrice, sort, pageNum, pageSize);
        return Result.success(resultDTO);
    }
}
