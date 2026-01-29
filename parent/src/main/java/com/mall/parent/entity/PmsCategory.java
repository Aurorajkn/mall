package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品分类表
 */
@Data
@TableName("pms_category")
public class PmsCategory implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId; // 上级分类ID，0为一级
    private String name;
    
    // 新增字段
    private String icon; // 菜单图标
    @TableField("banner_url") // 数据库字段名是banner_url
    private String bannerUrl; // 分类广告图
    private Integer navStatus; // 是否显示在导航栏: 0-否 1-是

    // 0->1级；1->2级；2->3级
    private Integer level;
    private Integer sort;
    
    // 业务字段 (数据库中不存在)
    @TableField(exist = false)
    private List<PmsCategory> children;
    
    private static final long serialVersionUID = 1L;
}