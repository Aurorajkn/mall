package com.mall.parent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.Result;
import com.mall.parent.entity.PmsCategory;
import com.mall.parent.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类列表
     * @return 分类列表
     */
    @GetMapping
    public Result<List<PmsCategory>> getAllCategories() {
        log.info("获取所有分类列表");
        List<PmsCategory> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }
    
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
    
    /**
     * 根据前端需要，提供另一个路径的分类树形结构接口
     * @return 分类树形结构
     */
    @GetMapping("/product/category/list/tree")
    public Result<List<PmsCategory>> productListWithTree() {
        log.info("获取商品分类树形结构(产品路径)");
        List<PmsCategory> categoryTree = categoryService.listWithTree();
        return Result.success(categoryTree);
    }

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    @GetMapping("/{id}")
    public Result<PmsCategory> getCategoryById(@PathVariable Long id) {
        log.info("获取分类详情，id={}", id);
        PmsCategory category = categoryService.getCategoryById(id);
        return Result.success(category);
    }

    /**
     * 获取一级分类列表
     * @return 一级分类列表
     */
    @GetMapping("/level1")
    public Result<List<PmsCategory>> getLevelOneCategories() {
        log.info("获取一级分类列表");
        List<PmsCategory> categories = categoryService.getLevelOneCategories();
        return Result.success(categories);
    }

    /**
     * 获取二级分类列表
     * @param parentId 父分类ID
     * @return 二级分类列表
     */
    @GetMapping("/level2/{parentId}")
    public Result<List<PmsCategory>> getLevelTwoCategories(@PathVariable Long parentId) {
        log.info("获取二级分类列表，parentId={}", parentId);
        List<PmsCategory> categories = categoryService.getLevelTwoCategories(parentId);
        return Result.success(categories);
    }

    /**
     * 分页获取分类列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分类分页列表
     */
    @GetMapping("/page")
    public Result<Page<PmsCategory>> getCategoryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页获取分类列表，pageNum={}, pageSize={}", pageNum, pageSize);
        Page<PmsCategory> categoryPage = categoryService.getCategoryPage(pageNum, pageSize);
        return Result.success(categoryPage);
    }

    /**
     * 创建分类
     * @param category 分类信息
     * @return 创建结果
     */
    @PostMapping
    public Result<String> createCategory(@RequestBody PmsCategory category) {
        log.info("创建分类，category={}", category);
        boolean result = categoryService.createCategory(category);
        if (result) {
            return Result.success("分类创建成功");
        } else {
            return Result.error("分类创建失败");
        }
    }

    /**
     * 更新分类
     * @param id 分类ID
     * @param category 分类信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result<String> updateCategory(@PathVariable Long id, @RequestBody PmsCategory category) {
        log.info("更新分类，id={}, category={}", id, category);
        category.setId(id); // 确保ID一致
        boolean result = categoryService.updateCategory(category);
        if (result) {
            return Result.success("分类更新成功");
        } else {
            return Result.error("分类更新失败");
        }
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        log.info("删除分类，id={}", id);
        boolean result = categoryService.deleteCategory(id);
        if (result) {
            return Result.success("分类删除成功");
        } else {
            return Result.error("分类删除失败，可能存在子分类");
        }
    }
}
