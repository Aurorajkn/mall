package com.mall.parent.entity.es;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;
import org.springframework.data.elasticsearch.annotations.Setting;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品ES实体类
 */
@Data
@Document(indexName = "product", shards = 1, replicas = 0)
@Setting(settingPath = "elasticsearch-settings.json")
public class EsProduct implements Serializable {
    @Id
    private Long id;

    @Field(type = FieldType.Long)
    private Long categoryId;

    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "mixed_analyzer", searchAnalyzer = "ik_synonym_analyzer"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword),
            @InnerField(suffix = "pinyin", type = FieldType.Text, analyzer = "pinyin_analyzer")
        }
    )
    private String name;

    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "mixed_analyzer", searchAnalyzer = "ik_synonym_analyzer"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword),
            @InnerField(suffix = "pinyin", type = FieldType.Text, analyzer = "pinyin_analyzer")
        }
    )
    private String subTitle;

    @Field(type = FieldType.Keyword, index = false)
    private String pic; // 主图

    @Field(type = FieldType.Keyword, index = false)
    private String albumPics; // 画册图片，逗号分割

    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "mixed_analyzer", searchAnalyzer = "ik_synonym_analyzer"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword),
            @InnerField(suffix = "pinyin", type = FieldType.Text, analyzer = "pinyin_analyzer")
        }
    )
    private String brand; // 品牌名称

    @Field(type = FieldType.Double)
    private BigDecimal price;

    @Field(type = FieldType.Double)
    private BigDecimal originalPrice;

    @Field(type = FieldType.Integer)
    private Integer stock;

    @Field(type = FieldType.Integer)
    private Integer sale; // 销量

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String description; // HTML详情

    @Field(type = FieldType.Text, index = false)
    private String specs; // 商品规格，JSON格式

    @Field(type = FieldType.Integer)
    private Integer publishStatus; // 0->下架；1->上架

    @Field(type = FieldType.Date)
    private String createTime;

    private static final long serialVersionUID = 1L;
}