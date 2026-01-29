package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 收货地址表
 */
@Data
@TableName("ums_address")
public class UmsAddress {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String name;
    private String phone;
    private String province;
    private String city;
    private String region; // 区/县
    private String detailAddress;

    // 0->否；1->是
    private Integer defaultStatus;
}