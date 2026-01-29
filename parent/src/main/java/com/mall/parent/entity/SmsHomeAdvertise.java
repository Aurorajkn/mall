package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 首页轮播图
 */
@Data
@TableName("sms_home_advertise")
public class SmsHomeAdvertise {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String pic;
    private String url;

    // 0->下线；1->上线
    private Integer status;
    private Integer sort;
}