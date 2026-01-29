package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 区县实体类
 */
@Data
@TableName("area")
public class Area {
    private Integer id;
    @TableField("areaID")
    private String areaID;
    private String area;
    private String father;
}
