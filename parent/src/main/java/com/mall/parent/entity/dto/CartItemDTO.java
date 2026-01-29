package com.mall.parent.entity.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 购物车商品DTO
 */
@Data
public class CartItemDTO {
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @NotNull(message = "商品数量不能为空")
    @Positive(message = "商品数量必须大于0")
    private Integer quantity;
    
    @NotNull(message = "商品图片不能为空")
    private String productPic;
    
    @NotNull(message = "商品名称不能为空")
    private String productName;
    
    @NotNull(message = "商品价格不能为空")
    @Positive(message = "商品价格必须大于0")
    private BigDecimal productPrice;
}

