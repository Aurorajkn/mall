package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品信息表
 */
@Data
@TableName("pms_product")
public class PmsProduct implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;
    private String name;
    private String subTitle;
    private String pic; // 主图
    private String albumPics; // 画册图片，逗号分割
    private String brand; // 品牌名称

    private BigDecimal price;
    private BigDecimal originalPrice;

    private Integer stock;
    private Integer sale; // 销量

    private String description; // HTML详情
    private String specs; // 商品规格，JSON格式

    // 0->下架；1->上架
    private Integer publishStatus;

    private LocalDateTime createTime;
    
    private static final long serialVersionUID = 1L;
}