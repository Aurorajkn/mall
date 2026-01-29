package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.entity.Area;
import com.mall.parent.entity.City;
import com.mall.parent.entity.Province;
import com.mall.parent.mapper.AreaMapper;
import com.mall.parent.mapper.CityMapper;
import com.mall.parent.mapper.ProvinceMapper;
import com.mall.parent.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegionServiceImpl implements RegionService {

    @Autowired
    private AreaMapper areaMapper;

    @Autowired
    private CityMapper cityMapper;

    @Autowired
    private ProvinceMapper provinceMapper;


    @Override
    public List<Province> getProvinces() {
        return provinceMapper.selectList(null);
    }

    @Override
    public List<City> getCities(String provinceId) {
        return cityMapper.selectList(new QueryWrapper<City>().eq("father", provinceId));
    }

    @Override
    public List<Area> getAreas(String cityId) {
        return areaMapper.selectList(new QueryWrapper<Area>().eq("father", cityId));
    }
}
