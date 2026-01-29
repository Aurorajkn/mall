package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 省份实体类
 */
@Data
@TableName("province")
public class Province {
    private Integer id;
    @TableField("provinceID")
    private String provinceID;
    private String province;
}
