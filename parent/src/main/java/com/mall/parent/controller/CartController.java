package com.mall.parent.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.entity.OmsCartItem;
import com.mall.parent.entity.dto.CartItemDTO;
import com.mall.parent.mapper.CartItemMapper;
import com.mall.parent.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;
// 购物车管理
@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private CartItemMapper cartItemMapper;

    // 1. 获取我的购物车列表
    @GetMapping("/list")
    public Result<List<OmsCartItem>> list() {
        log.info("获取我的购物车列表");
        Long userId = UserContext.getUserId();
        List<OmsCartItem> list =cartService.getList(userId);
        return Result.success(list);
    }

    // 2. 添加商品到购物车（使用Bean Validation）
    @PostMapping("/add")
    public Result add(@Valid @RequestBody CartItemDTO cartItemDTO) {
        Long userId = UserContext.getUserId();
        // 将DTO转换为Entity
        OmsCartItem cartItem = new OmsCartItem();
        BeanUtils.copyProperties(cartItemDTO, cartItem);
        cartItem.setUserId(userId);
        cartService.add(cartItem);
        return Result.success("添加成功");
    }

    // 3. 修改购物车数量（使用Bean Validation）
    @PostMapping("/update/{id}")
    public Result updateQuantity(
            @PathVariable @NotNull(message = "购物车项ID不能为空") Long id, 
            @RequestParam @NotNull(message = "数量不能为空") @Positive(message = "数量必须大于0") Integer quantity) {
        OmsCartItem item = new OmsCartItem();
        item.setId(id);
        item.setQuantity(quantity);
        cartService.updateQuantity(item);
        return Result.success("修改成功");
    }

    // 4. 删除购物车商品
    @PostMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        cartService.deleteById(id);
        return Result.success("删除成功");
    }
}