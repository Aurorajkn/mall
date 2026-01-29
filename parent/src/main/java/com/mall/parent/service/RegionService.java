package com.mall.parent.service;


import com.mall.parent.entity.Area;
import com.mall.parent.entity.City;
import com.mall.parent.entity.Province;

import java.util.List;

public interface RegionService {

    // 获取省份列表
    List<Province> getProvinces();

    // 根据省份ID获取城市列表
    List<City> getCities(String provinceId);

    // 根据城市ID获取区县列表
    List<Area> getAreas(String cityId);
}
