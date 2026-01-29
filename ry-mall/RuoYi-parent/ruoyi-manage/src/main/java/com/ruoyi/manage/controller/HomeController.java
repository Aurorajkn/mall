package com.ruoyi.manage.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.manage.domain.vo.HomeDataVo;
import com.ruoyi.manage.service.impl.HomeServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页数据大屏Controller
 */
@RestController
@RequestMapping("/monitor/server")
public class HomeController {

    @Autowired
    private HomeServiceImpl homeService;

    /**
     * 获取首页聚合数据
     */
    @GetMapping("/dashboard")
    public AjaxResult getDashboardData() {
        HomeDataVo data = homeService.getHomeData();
        return AjaxResult.success(data);
    }
}