package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.entity.UmsAddress;
import com.mall.parent.mapper.AddressMapper;
import com.mall.parent.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public List<UmsAddress> getAddressList(Long userId) {
        return addressMapper.selectList(new QueryWrapper<UmsAddress>().eq("user_id", userId));
    }

    /**
     * 保存或更新地址
     * 需要事务保证多个操作的原子性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(UmsAddress address) {
        if (address.getDefaultStatus() == 1) {
            // 如果新地址设为默认，先把其他的默认取消
            UmsAddress update = new UmsAddress();
            update.setDefaultStatus(0);
            addressMapper.update(update, new QueryWrapper<UmsAddress>().eq("user_id", address.getUserId()));
        }

        if (address.getId() != null) {
            addressMapper.updateById(address);
        } else {
            addressMapper.insert(address);
        }
    }

    /**
     * 删除地址
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        addressMapper.deleteById(id);
    }

    /**
     * 设置默认地址
     * 需要事务保证两个更新操作的原子性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultStatus(Long userId, Long id) {
        // 先把所有地址的默认状态取消
        UmsAddress update = new UmsAddress();
        update.setDefaultStatus(0);
        addressMapper.update(update, new QueryWrapper<UmsAddress>().eq("user_id", userId));

        // 再把指定地址设为默认
        UmsAddress defaultAddress = new UmsAddress();
        defaultAddress.setId(id);
        defaultAddress.setDefaultStatus(1);
        addressMapper.updateById(defaultAddress);
    }
}
