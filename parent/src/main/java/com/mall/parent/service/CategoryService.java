package com.mall.parent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.PmsCategory;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有分类列表
     * @return 分类列表
     */
    List<PmsCategory> getAllCategories();

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    PmsCategory getCategoryById(Long id);

    /**
     * 获取一级分类列表
     * @return 一级分类列表
     */
    List<PmsCategory> getLevelOneCategories();

    /**
     * 获取二级分类列表
     * @param parentId 父分类ID
     * @return 二级分类列表
     */
    List<PmsCategory> getLevelTwoCategories(Long parentId);

    /**
     * 分页获取分类列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分类分页列表
     */
    Page<PmsCategory> getCategoryPage(Integer pageNum, Integer pageSize);

    /**
     * 创建分类
     * @param category 分类信息
     * @return 创建结果
     */
    boolean createCategory(PmsCategory category);

    /**
     * 更新分类
     * @param category 分类信息
     * @return 更新结果
     */
    boolean updateCategory(PmsCategory category);

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    boolean deleteCategory(Long id);

    /**
     * 获取分类树形结构
     * @return 分类树形结构
     */
    List<PmsCategory> listWithTree();
}
