package com.mall.parent.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.Result;
import com.mall.parent.entity.SmsHomeAdvertise;
import com.mall.parent.mapper.HomeAdvertiseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页轮播图控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/home/advertise")
public class HomeAdvertiseController {

    @Autowired
    private HomeAdvertiseMapper homeAdvertiseMapper;

    /**
     * 获取首页轮播图列表
     * @return 轮播图列表
     */
    @GetMapping("/list")
    public Result<List<SmsHomeAdvertise>> getAdvertiseList() {
        log.info("获取首页轮播图列表");
        // 只查询已上线的轮播图（status=1），并按排序字段排序
        QueryWrapper<SmsHomeAdvertise> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                .orderByAsc("sort");
        List<SmsHomeAdvertise> advertiseList = homeAdvertiseMapper.selectList(queryWrapper);
        return Result.success(advertiseList);
    }
}
