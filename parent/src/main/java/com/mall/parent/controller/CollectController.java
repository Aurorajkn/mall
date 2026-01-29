package com.mall.parent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.Result;
import com.mall.parent.service.CollectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/collect")
public class CollectController {

    @Autowired
    private CollectService collectService;

    /**
     * 添加商品到收藏
     */
    @PostMapping("/add/{productId}")
    public Result<String> addCollect(@PathVariable Long productId) {
        log.info("添加商品到收藏，productId={}",productId);
        collectService.addCollect(productId);
        return Result.success("收藏成功");
    }

    /**
     * 取消收藏
     */
    @PostMapping("/delete/{productId}")
    public Result<String> deleteCollect(@PathVariable Long productId) {
        log.info("取消收藏，productId={}",productId);
        collectService.deleteCollect(productId);
        return Result.success("取消收藏成功");
    }

    /**
     * 获取用户收藏列表
     */
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> getCollectList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        log.info("获取用户收藏列表，pageNum={}, pageSize={}", pageNum, pageSize);
        Page<Map<String, Object>> collectList = collectService.getCollectList(pageNum, pageSize);
        return Result.success(collectList);
    }

    /**
     * 检查商品是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> checkCollect(@RequestParam Long productId) {
        log.info("检查商品是否已收藏，productId={}", productId);
        boolean isCollected = collectService.isCollected(productId);
        return Result.success(isCollected);
    }
}