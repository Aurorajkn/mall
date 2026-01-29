package com.mall.parent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商品评价表
 */
@Data
@TableName("pms_comment")
public class PmsComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId; //前端传递
    private Long userId;

    private String nickname;
    private String avatar;

    private String content; //前端传递
    private Integer rating; // 评分 // 前端传递
    private String orderSn; //订单号

    private LocalDateTime createTime;
}