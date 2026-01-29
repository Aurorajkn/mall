package com.mall.parent.entity.dto;

import com.mall.parent.entity.es.EsProduct;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 商品搜索结果DTO
 */
public class EsProductSearchResultDTO {
    /**
     * 商品列表
     */
    private Page<EsProduct> products;
    
    /**
     * 品牌列表
     */
    private List<String> brands;
    
    /**
     * 分类列表
     */
    private List<CategoryCountDTO> categories;
    
    /**
     * 价格区间统计
     */
    private PriceRangeDTO priceRange;
    
    public EsProductSearchResultDTO() {
    }
    
    public EsProductSearchResultDTO(Page<EsProduct> products) {
        this.products = products;
    }
    
    public EsProductSearchResultDTO(Page<EsProduct> products, List<String> brands, 
                                   List<CategoryCountDTO> categories, PriceRangeDTO priceRange) {
        this.products = products;
        this.brands = brands;
        this.categories = categories;
        this.priceRange = priceRange;
    }
    
    // getter and setter
    public Page<EsProduct> getProducts() {
        return products;
    }
    
    public void setProducts(Page<EsProduct> products) {
        this.products = products;
    }
    
    public List<String> getBrands() {
        return brands;
    }
    
    public void setBrands(List<String> brands) {
        this.brands = brands;
    }
    
    public List<CategoryCountDTO> getCategories() {
        return categories;
    }
    
    public void setCategories(List<CategoryCountDTO> categories) {
        this.categories = categories;
    }
    
    public PriceRangeDTO getPriceRange() {
        return priceRange;
    }
    
    public void setPriceRange(PriceRangeDTO priceRange) {
        this.priceRange = priceRange;
    }
    
    /**
     * 分类计数DTO
     */
    public static class CategoryCountDTO {
        private Long categoryId;
        private Long count;
        
        public CategoryCountDTO() {
        }
        
        public CategoryCountDTO(Long categoryId, Long count) {
            this.categoryId = categoryId;
            this.count = count;
        }
        
        // getter and setter
        public Long getCategoryId() {
            return categoryId;
        }
        
        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }
        
        public Long getCount() {
            return count;
        }
        
        public void setCount(Long count) {
            this.count = count;
        }
    }
    
    /**
     * 价格区间DTO
     */
    public static class PriceRangeDTO {
        private Double minPrice;
        private Double maxPrice;
        
        public PriceRangeDTO() {
        }
        
        public PriceRangeDTO(Double minPrice, Double maxPrice) {
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }
        
        // getter and setter
        public Double getMinPrice() {
            return minPrice;
        }
        
        public void setMinPrice(Double minPrice) {
            this.minPrice = minPrice;
        }
        
        public Double getMaxPrice() {
            return maxPrice;
        }
        
        public void setMaxPrice(Double maxPrice) {
            this.maxPrice = maxPrice;
        }
    }
}