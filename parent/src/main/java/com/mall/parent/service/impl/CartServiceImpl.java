package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.entity.OmsCartItem;
import com.mall.parent.mapper.CartItemMapper;
import com.mall.parent.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartItemMapper cartItemMapper;

    @Override
    public List<OmsCartItem> getList(Long userId) {
        return cartItemMapper.selectList(new QueryWrapper<OmsCartItem>().eq("user_id", userId));
    }

    /**
     * 添加购物车商品
     * 需要事务保证查询和插入/更新的原子性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(OmsCartItem cartItem) {
        // 判断购物车里是否已经有这个商品
        OmsCartItem existItem = cartItemMapper.selectOne(new QueryWrapper<OmsCartItem>()
                .eq("user_id", cartItem.getUserId())
                .eq("product_id", cartItem.getProductId()));

        if (existItem != null) {
            // 如果有，数量累加
            existItem.setQuantity(existItem.getQuantity() + cartItem.getQuantity());
            cartItemMapper.updateById(existItem);
        } else {
            // 如果没有，新增一条
            cartItem.setCreateDate(LocalDateTime.now());
            cartItemMapper.insert(cartItem);
        }
    }

    /**
     * 更新购物车商品数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(OmsCartItem item) {
        cartItemMapper.updateById(item);
    }

    /**
     * 删除购物车商品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        cartItemMapper.deleteById(id);
    }
}
