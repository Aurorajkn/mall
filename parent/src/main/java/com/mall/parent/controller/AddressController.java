package com.mall.parent.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.entity.UmsAddress;
import com.mall.parent.mapper.AddressMapper;
import com.mall.parent.service.AddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// 地址管理
@Slf4j
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private AddressService addressService;

    // 1. 获取地址列表
    @GetMapping("/list")
    public Result<List<UmsAddress>> list() {
        log.info("获取地址列表");
        Long userId = UserContext.getUserId();
        List<UmsAddress> list =addressService.getAddressList(userId);
        return Result.success(list);
    }

    // 2. 新增/修改地址
    @PostMapping("/save")
    public Result save(@RequestBody UmsAddress address) {
        log.info("新增/修改地址");
        Long userId = UserContext.getUserId();
        address.setUserId(userId);
        addressService.saveOrUpdate(address);
        return Result.success(null);
    }

    // 3. 删除地址
    @PostMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除地址");
        addressService.delete(id);
        return Result.success("删除成功");
    }

    // 4. 设置默认地址
    @PostMapping("/setDefault/{id}")
    public Result setDefault(@PathVariable Long id) {
        log.info("设置默认地址");
        Long userId = UserContext.getUserId();
        addressService.setDefaultStatus(userId,id);
        return Result.success("设置默认地址成功");
    }
}