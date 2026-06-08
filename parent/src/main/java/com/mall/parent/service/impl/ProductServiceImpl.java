package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.BusinessException;
import com.mall.parent.entity.PmsProduct;
import com.mall.parent.mapper.ProductMapper;
import com.mall.parent.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Cacheable(value = "productDetail", key = "#p0")
    public PmsProduct getProductInfo(Long id) {
        if(id == null){
            throw new BusinessException("商品ID不能为空");
        }
        PmsProduct pmsProduct = productMapper.selectById(id);
        if(pmsProduct == null){
            throw new BusinessException("商品不存在");
        }
        return pmsProduct;
    }

    @Override
    public List<PmsProduct> getProductList(Page<PmsProduct> page, String sort, List<String> brands, BigDecimal minPrice, BigDecimal maxPrice, String keyword) {
        QueryWrapper<PmsProduct> wrapper = new QueryWrapper<>();
        wrapper.eq("publish_status", 1);
        
        // 应用搜索关键词
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("name", keyword).or().like("description", keyword);
        }
        
        // 应用筛选条件
        applyFilters(wrapper, brands, minPrice, maxPrice);
        
        // 根据sort参数设置排序规则
        applySorting(wrapper, sort);
        
        productMapper.selectPage(page, wrapper);
        return page.getRecords();
    }

    @Override
    public List<PmsProduct> getProductListByCategory(Page<PmsProduct> page, String sort, Long categoryId, List<String> brands, BigDecimal minPrice, BigDecimal maxPrice, String keyword) {
        QueryWrapper<PmsProduct> wrapper = new QueryWrapper<>();
        wrapper.eq("publish_status", 1);
        
        // 根据分类ID筛选
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        
        // 应用搜索关键词
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("name", keyword).or().like("description", keyword);
        }
        
        // 应用筛选条件
        applyFilters(wrapper, brands, minPrice, maxPrice);
        
        // 根据sort参数设置排序规则
        applySorting(wrapper, sort);
        
        productMapper.selectPage(page, wrapper);
        return page.getRecords();
    }
    
    /**
     * 应用筛选条件
     * @param wrapper 查询包装器
     * @param brands 品牌列表
     * @param minPrice 最小价格
     * @param maxPrice 最大价格
     */
    private void applyFilters(QueryWrapper<PmsProduct> wrapper, List<String> brands, BigDecimal minPrice, BigDecimal maxPrice) {
        // 品牌筛选
        if (brands != null && !brands.isEmpty()) {
            wrapper.in("brand", brands);
        }
        
        // 价格区间筛选
        if (minPrice != null) {
            wrapper.ge("price", minPrice);
        }
        if (maxPrice != null) {
            wrapper.le("price", maxPrice);
        }
    }
    
    /**
     * 应用排序规则
     * @param wrapper 查询包装器
     * @param sort 排序方式
     */
    private void applySorting(QueryWrapper<PmsProduct> wrapper, String sort) {
        if (sort != null) {
            switch (sort) {
                case "sales":
                    wrapper.orderByDesc("sale");
                    break;
                case "price_asc":
                    wrapper.orderByAsc("price");
                    break;
                case "price_desc":
                    wrapper.orderByDesc("price");
                    break;
                default:
                    wrapper.orderByDesc("create_time");
                    break;
            }
        } else {
            wrapper.orderByDesc("create_time");
        }
    }

    /**
     * 检查并扣减库存
     * 使用乐观锁防止并发问题
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "productDetail", key = "#productId")
    public boolean checkAndReduceStock(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new BusinessException("商品ID和数量不能为空，且数量必须大于0");
        }

        // 1. 查询商品信息
        PmsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 2. 检查商品是否上架
        if (product.getPublishStatus() == null || product.getPublishStatus() != 1) {
            throw new BusinessException("商品已下架，无法购买");
        }

        // 3. 检查库存是否充足
        if (product.getStock() == null || product.getStock() < quantity) {
            throw new BusinessException(String.format("商品库存不足，当前库存：%d，需要：%d", 
                product.getStock() != null ? product.getStock() : 0, quantity));
        }

        // 4. 使用乐观锁扣减库存（WHERE stock >= quantity 防止超卖）
        UpdateWrapper<PmsProduct> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", productId)
                .ge("stock", quantity)  // 库存必须大于等于购买数量
                .setSql("stock = stock - " + quantity);  // 扣减库存

        int updateCount = productMapper.update(null, updateWrapper);
        if (updateCount == 0) {
            // 更新失败，可能是库存不足或商品不存在
            // 重新查询确认库存
            PmsProduct currentProduct = productMapper.selectById(productId);
            if (currentProduct == null) {
                throw new BusinessException("商品不存在");
            }
            if (currentProduct.getStock() < quantity) {
                throw new BusinessException(String.format("商品库存不足，当前库存：%d，需要：%d", 
                    currentProduct.getStock(), quantity));
            }
            throw new BusinessException("库存扣减失败，请重试");
        }

        log.info("库存扣减成功，商品ID: {}, 扣减数量: {}, 剩余库存: {}", 
            productId, quantity, product.getStock() - quantity);
        return true;
    }

    /**
     * 更新商品信息（会清除缓存）
     */
    @Override
    @CacheEvict(value = "productDetail", key = "#product.id")
    public boolean updateProduct(PmsProduct product) {
        if (product == null || product.getId() == null) {
            throw new BusinessException("商品信息或商品ID不能为空");
        }
        int updateCount = productMapper.updateById(product);
        if (updateCount > 0) {
            log.info("商品更新成功，商品ID: {}", product.getId());
            return true;
        }
        return false;
    }

    /**
     * 恢复库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "productDetail", key = "#productId")
    public void restoreStock(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new BusinessException("商品ID和数量不能为空，且数量必须大于0");
        }

        // 1. 查询商品是否存在
        PmsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 2. 使用乐观锁恢复库存
        UpdateWrapper<PmsProduct> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", productId)
                .setSql("stock = stock + " + quantity);  // 恢复库存

        int updateCount = productMapper.update(null, updateWrapper);
        if (updateCount == 0) {
            // 更新失败，商品可能不存在
            throw new BusinessException("库存恢复失败，请重试");
        }

        log.info("库存恢复成功，商品ID: {}, 恢复数量: {}", productId, quantity);
    }
}
