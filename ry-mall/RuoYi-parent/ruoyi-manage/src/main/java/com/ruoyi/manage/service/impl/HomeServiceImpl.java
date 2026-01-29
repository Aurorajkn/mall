package com.ruoyi.manage.service.impl;

import com.ruoyi.manage.domain.vo.HomeDataVo;
import com.ruoyi.manage.mapper.OmsOrderMapper;
import com.ruoyi.manage.mapper.PmsProductMapper;
import com.ruoyi.manage.mapper.UmsUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 首页数据服务实现类
 */
@Service
public class HomeServiceImpl {

    @Autowired
    private OmsOrderMapper orderMapper;
    
    @Autowired
    private PmsProductMapper productMapper;
    
    @Autowired
    private UmsUserMapper userMapper;

    /**
     * 获取首页数据
     * @return 首页数据对象
     */
    public HomeDataVo getHomeData() {
        HomeDataVo vo = new HomeDataVo();

        // 1. 填充卡片数据
        vo.setTodayOrderCount(orderMapper.selectTodayOrderCount());
        vo.setTodaySales(orderMapper.selectTodaySales());
        vo.setTotalProductCount(productMapper
                .selectPmsProductList(null).size());
        vo.setTotalMemberCount(userMapper.selectUmsUserList(null).size());

        // 2. 填充折线图数据 (计算过去7天)
        List<String> dateList = new ArrayList<>();
        List<BigDecimal> salesList = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        // 循环过去7天 (包含今天)
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            // 存日期: "01-20"
            dateList.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));
            
            // 查该日期的销量
            BigDecimal dailySales = orderMapper.selectSalesByDate(dateStr);
            salesList.add(dailySales);
        }

        vo.setDateList(dateList);
        vo.setSalesList(salesList);

        return vo;
    }
}