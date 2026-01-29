package com.mall.parent.controller;


// 地区管理
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.Result;
import com.mall.parent.entity.Area;
import com.mall.parent.entity.City;
import com.mall.parent.entity.Province;
import com.mall.parent.mapper.AreaMapper;
import com.mall.parent.mapper.CityMapper;
import com.mall.parent.mapper.ProvinceMapper;
import com.mall.parent.service.RegionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/api/region")
public class RegionController {

    @Autowired
    private RegionService regionService;


    // 获取省份列表
    @GetMapping("/provinces")
    public Result<List<Province>> getProvinces() {
        log.info("获取省份列表");
        List<Province> provinces =regionService.getProvinces();
        return Result.success(provinces);
    }

    // 根据省份ID获取城市列表
    @GetMapping("/cities/{provinceId}")
    public Result<List<City>> getCities(@PathVariable String provinceId) {
        log.info("根据省份ID获取城市列表");
        List<City> cities=regionService.getCities(provinceId);
        return Result.success(cities);
    }

    // 根据城市ID获取区县列表
    @GetMapping("/areas/{cityId}")
    public Result<List<Area>> getAreas(@PathVariable String cityId) {
        log.info("根据城市ID获取区县列表");
        List<Area> areas =regionService.getAreas(cityId);
        return Result.success(areas);
    }
}
