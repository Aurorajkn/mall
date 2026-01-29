package com.mall.parent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.entity.PmsComment;
import com.mall.parent.service.CommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 商品评论管理模块
@Slf4j
@RestController
@RequestMapping("/api/commend")
public class CommendController {

    @Autowired
    private CommendService commendService;

    @GetMapping("/{id}")
    public Result<List<PmsComment>> getCommendListById(@PathVariable Long id){
        log.info("获取商品评价列表，id={}", id);
        List<PmsComment> commendList = commendService.getCommendListById(id);
        return Result.success(commendList);
    }

    @GetMapping("/page/{id}")
    public Result<Page<PmsComment>> getCommendPageById(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize){
        log.info("获取商品评价分页，id={}, pageNum={}, pageSize={}", id, pageNum, pageSize);
        Page<PmsComment> commendPage = commendService.getCommendPageById(id, pageNum, pageSize);
        return Result.success(commendPage);
    }

    @PostMapping("/add")
    public Result<String> addCommend(@RequestBody PmsComment commend){
        log.info("添加商品评价，commend={}", commend);
        
        // 获取当前用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            // 开发环境下使用默认用户ID进行测试
            userId = 1L;
            log.warn("当前用户未登录，使用默认用户ID: {}", userId);
        }
        
        commend.setUserId(userId);
        commendService.addCommend(commend);
        return Result.success("评价成功");
    }
}



