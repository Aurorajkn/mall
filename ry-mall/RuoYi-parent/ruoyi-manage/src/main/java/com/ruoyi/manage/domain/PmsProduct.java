package com.ruoyi.manage.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品信息对象 pms_product
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
public class PmsProduct extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 分类ID */
    @Excel(name = "分类ID")
    private Long categoryId;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String name;

    /** 副标题/卖点 */
    private String subTitle;

    /** 图片 */
    @Excel(name = "图片")
    private String pic;

    /** 画册图片，逗号分割 */
    private String albumPics;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 市场价 */
    @Excel(name = "市场价")
    private BigDecimal originalPrice;

    /** 库存 */
    @Excel(name = "库存")
    private Long stock;

    /** 销量 */
    @Excel(name = "销量")
    private Long sale;

    /** 商品详情(HTML) */
    private String description;

    /** 商品规格，JSON格式 */
    private String specs;

    /** 上架状态：0-&gt;下架；1-&gt;上架 */
    @Excel(name = "上架状态：0-&gt;下架；1-&gt;上架")
    private Long publishStatus;

    /** 品牌 */
    @Excel(name = "品牌")
    private String brand;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setCategoryId(Long categoryId) 
    {
        this.categoryId = categoryId;
    }

    public Long getCategoryId() 
    {
        return categoryId;
    }

    public void setName(String name) 
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }

    public void setSubTitle(String subTitle) 
    {
        this.subTitle = subTitle;
    }

    public String getSubTitle() 
    {
        return subTitle;
    }

    public void setPic(String pic) 
    {
        this.pic = pic;
    }

    public String getPic() 
    {
        return pic;
    }

    public void setAlbumPics(String albumPics) 
    {
        this.albumPics = albumPics;
    }

    public String getAlbumPics() 
    {
        return albumPics;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setOriginalPrice(BigDecimal originalPrice) 
    {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getOriginalPrice() 
    {
        return originalPrice;
    }

    public void setStock(Long stock) 
    {
        this.stock = stock;
    }

    public Long getStock() 
    {
        return stock;
    }

    public void setSale(Long sale) 
    {
        this.sale = sale;
    }

    public Long getSale() 
    {
        return sale;
    }

    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    public void setSpecs(String specs) 
    {
        this.specs = specs;
    }

    public String getSpecs() 
    {
        return specs;
    }

    public void setPublishStatus(Long publishStatus) 
    {
        this.publishStatus = publishStatus;
    }

    public Long getPublishStatus() 
    {
        return publishStatus;
    }

    public void setBrand(String brand) 
    {
        this.brand = brand;
    }

    public String getBrand() 
    {
        return brand;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("categoryId", getCategoryId())
            .append("name", getName())
            .append("subTitle", getSubTitle())
            .append("pic", getPic())
            .append("albumPics", getAlbumPics())
            .append("price", getPrice())
            .append("originalPrice", getOriginalPrice())
            .append("stock", getStock())
            .append("sale", getSale())
            .append("description", getDescription())
            .append("specs", getSpecs())
            .append("publishStatus", getPublishStatus())
            .append("createTime", getCreateTime())
            .append("brand", getBrand())
            .toString();
    }
}
