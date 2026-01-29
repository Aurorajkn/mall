package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@TableName("ums_user")
public class UmsUser implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    @TableField(exist = false)
    private String confirmPassword;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;

    // 1->男；2->女；3->保密
    private Integer gender;

    // 0->禁用；1->启用
    private Integer status;

    private LocalDateTime createTime;
    
    private static final long serialVersionUID = 1L;
}