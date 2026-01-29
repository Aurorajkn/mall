package com.mall.parent.controller;

import com.mall.parent.common.Result;
import com.mall.parent.entity.PmsCategory;
import com.mall.parent.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品分类控制器（产品路径）
 */
@Slf4j
@RestController
@RequestMapping("/api/product/category")
public class ProductCategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取商品分类树形结构
     * @return 分类树形结构
     */
    @GetMapping("/list/tree")
    public Result<List<PmsCategory>> listWithTree() {
        log.info("获取商品分类树形结构");
        List<PmsCategory> categoryTree = categoryService.listWithTree();
        return Result.success(categoryTree);
    }
}