package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.PmsCategory;
import com.mall.parent.mapper.CategoryMapper;
import com.mall.parent.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

/**
 * 商品分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<PmsCategory> getAllCategories() {
        // 1. 定义缓存 Key
        String key = "mall:category:all";

        // 2. 先查 Redis
        String categoryJson = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(categoryJson)) {
            // 命中缓存，直接转换 JSON 返回
            return JSONUtil.toList(categoryJson, PmsCategory.class);
        }

        // 3. Redis 没命中，查数据库
        QueryWrapper<PmsCategory> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort");
        List<PmsCategory> result = categoryMapper.selectList(wrapper);

        // 4. 存入 Redis
        String jsonStr = JSONUtil.toJsonStr(result);
        // 1天 + 随机0-1小时，防止缓存雪崩
        long expireTime = 24 + (long) (Math.random() * 60 * 60);
        redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);

        return result;
    }

    @Override
    public PmsCategory getCategoryById(Long id) {
        // 1. 定义缓存 Key
        String key = "mall:category:id:" + id;

        // 2. 先查 Redis
        String categoryJson = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(categoryJson)) {
            // 命中缓存，直接转换 JSON 返回
            return JSONUtil.toBean(categoryJson, PmsCategory.class);
        }

        // 3. Redis 没命中，查数据库
        PmsCategory result = categoryMapper.selectById(id);

        // 4. 存入 Redis
        if (result != null) {
            String jsonStr = JSONUtil.toJsonStr(result);
            // 1天 + 随机0-1小时，防止缓存雪崩
            long expireTime = 24 + (long) (Math.random() * 60 * 60);
            redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);
        }

        return result;
    }

    @Override
    public List<PmsCategory> getLevelOneCategories() {
        // 1. 定义缓存 Key
        String key = "mall:category:level:1";

        // 2. 先查 Redis
        String categoryJson = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(categoryJson)) {
            // 命中缓存，直接转换 JSON 返回
            return JSONUtil.toList(categoryJson, PmsCategory.class);
        }

        // 3. Redis 没命中，查数据库
        QueryWrapper<PmsCategory> wrapper = new QueryWrapper<>();
        wrapper.eq("level", 0); // 0表示一级分类
        wrapper.orderByAsc("sort");
        List<PmsCategory> result = categoryMapper.selectList(wrapper);

        // 4. 存入 Redis
        String jsonStr = JSONUtil.toJsonStr(result);
        // 1天 + 随机0-1小时，防止缓存雪崩
        long expireTime = 24 + (long) (Math.random() * 60 * 60);
        redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);

        return result;
    }

    @Override
    public List<PmsCategory> getLevelTwoCategories(Long parentId) {
        // 1. 定义缓存 Key
        String key = "mall:category:level:2:parent:" + parentId;

        // 2. 先查 Redis
        String categoryJson = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(categoryJson)) {
            // 命中缓存，直接转换 JSON 返回
            return JSONUtil.toList(categoryJson, PmsCategory.class);
        }

        // 3. Redis 没命中，查数据库
        QueryWrapper<PmsCategory> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        wrapper.eq("level", 1); // 1表示二级分类
        wrapper.orderByAsc("sort");
        List<PmsCategory> result = categoryMapper.selectList(wrapper);

        // 4. 存入 Redis
        String jsonStr = JSONUtil.toJsonStr(result);
        // 1天 + 随机0-1小时，防止缓存雪崩
        long expireTime = 24 + (long) (Math.random() * 60 * 60);
        redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);

        return result;
    }

    @Override
    public Page<PmsCategory> getCategoryPage(Integer pageNum, Integer pageSize) {
        // 设置默认分页参数
        if (pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize <= 0 || pageSize > 100) {
            pageSize = 10;
        }

        // 创建分页对象
        Page<PmsCategory> page = new Page<>(pageNum, pageSize);

        // 创建查询条件
        QueryWrapper<PmsCategory> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort");

        // 执行分页查询
        categoryMapper.selectPage(page, wrapper);

        return page;
    }

    @Override
    public boolean createCategory(PmsCategory category) {
        // 设置分类级别
        if (category.getParentId() == null || category.getParentId() == 0) {
            category.setLevel(0); // 一级分类
        } else {
            // 根据父分类的级别设置当前分类的级别
            PmsCategory parentCategory = categoryMapper.selectById(category.getParentId());
            if (parentCategory != null) {
                category.setLevel(parentCategory.getLevel() + 1);
            } else {
                category.setLevel(1); // 默认二级分类
            }
        }

        // 默认排序值
        if (category.getSort() == null) {
            category.setSort(0);
        }

        // 默认导航状态
        if (category.getNavStatus() == null) {
            category.setNavStatus(1); // 默认显示在导航栏
        }

        int result = categoryMapper.insert(category);
        if (result > 0) {
            // 删除所有分类相关的Redis缓存，确保数据一致性
            Set<String> keys = redisTemplate.keys("mall:category:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        return result > 0;
    }

    @Override
    public boolean updateCategory(PmsCategory category) {
        // 如果修改了父分类，需要更新分类级别
        if (category.getParentId() != null) {
            if (category.getParentId() == 0) {
                category.setLevel(0); // 一级分类
            } else {
                // 根据父分类的级别设置当前分类的级别
                PmsCategory parentCategory = categoryMapper.selectById(category.getParentId());
                if (parentCategory != null) {
                    category.setLevel(parentCategory.getLevel() + 1);
                } else {
                    category.setLevel(1); // 默认二级分类
                }
            }
        }

        int result = categoryMapper.updateById(category);
        if (result > 0) {
            // 删除所有分类相关的Redis缓存，确保数据一致性
            Set<String> keys = redisTemplate.keys("mall:category:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        return result > 0;
    }

    @Override
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        QueryWrapper<PmsCategory> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", id);
        int count = Math.toIntExact(categoryMapper.selectCount(wrapper));
        if (count > 0) {
            // 有子分类，不能直接删除
            return false;
        }

        // 执行删除
        int result = categoryMapper.deleteById(id);
        if (result > 0) {
            // 删除所有分类相关的Redis缓存，确保数据一致性
            Set<String> keys = redisTemplate.keys("mall:category:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        return result > 0;
    }

    @Override
    public List<PmsCategory> listWithTree() {
        // 1. 定义缓存 Key
        String key = "mall:category:tree";

        // 2. 先查 Redis
        String categoryJson = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(categoryJson)) {
            // 命中缓存，直接转换 JSON 返回
            return JSONUtil.toList(categoryJson, PmsCategory.class);
        }

        // 3. Redis 没命中，查数据库（原有逻辑）
        List<PmsCategory> allCategories = categoryMapper.selectList(null);
        // 2. 使用 Stream 流组装成树形结构
        List<PmsCategory> tree = allCategories.stream()
            // 2.1 找到所有一级分类 (parent_id 为 0)
            .filter(category -> category.getParentId() == 0)
            .map(menu -> {
                menu.setChildren(getChildrens(menu, allCategories));
                return menu;
            })
            // 2.2 排序 (处理空指针，数字小的在前)
            .sorted((menu1, menu2) -> (menu1.getSort() == null ? 0 : menu1.getSort()) - (menu2.getSort() == null ? 0 : menu2.getSort()))
            .collect(java.util.stream.Collectors.toList());

        // 4. 存入 Redis (设置过期时间，例如 1 天，防止死数据)
        // 同时也为了防止缓存雪崩，可以加一个随机时间
        String jsonStr = JSONUtil.toJsonStr(tree);
        // 1天 + 随机0-1小时，防止缓存雪崩
        long expireTime = 24 + (long) (Math.random() * 60 * 60);
        redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);

        return tree;
    }

    /**
     * 递归查找子菜单
     * @param root 当前父菜单
     * @param all 所有菜单数据
     */
    private List<PmsCategory> getChildrens(PmsCategory root, List<PmsCategory> all) {
        return all.stream()
            // 过滤出当前菜单的子菜单 (子菜单的 parentId == 当前菜单的 id)
            .filter(category -> category.getParentId().equals(root.getId()))
            .map(category -> {
                // 递归：继续找子菜单的子菜单
                category.setChildren(getChildrens(category, all));
                return category;
            })
            // 排序
            .sorted((menu1, menu2) -> (menu1.getSort() == null ? 0 : menu1.getSort()) - (menu2.getSort() == null ? 0 : menu2.getSort()))
            .collect(java.util.stream.Collectors.toList());
    }
}
