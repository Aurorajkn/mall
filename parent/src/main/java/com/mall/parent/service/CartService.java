package com.mall.parent.service;

import com.mall.parent.entity.OmsCartItem;

import java.util.List;

public interface CartService {
    List<OmsCartItem> getList(Long userId);

    void add(OmsCartItem cartItem);

    void updateQuantity(OmsCartItem item);

    void deleteById(Long id);
}
