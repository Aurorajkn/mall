package com.mall.parent.service;

import com.mall.parent.entity.UmsAddress;

import java.util.List;

public interface AddressService {
    
    List<UmsAddress> getAddressList(Long userId);

    void saveOrUpdate(UmsAddress address);

    void delete(Long id);

    void setDefaultStatus(Long userId, Long id);
}
