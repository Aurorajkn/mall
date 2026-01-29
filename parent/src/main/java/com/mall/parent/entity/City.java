package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 城市实体类
 */
@Data
@TableName("city")
public class City {
    private Integer id;
    @TableField("cityID")
    private String cityID;
    private String city;
    private String father;
}
