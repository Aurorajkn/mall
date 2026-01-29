package com.ruoyi.manage.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 首页数据大屏展示对象
 */
@Data
public class HomeDataVo {
    // 1. 顶部卡片数据
    private Integer todayOrderCount;    // 今日订单数
    private BigDecimal todaySales;      // 今日销售额
    private Integer totalProductCount;  // 上架商品总数
    private Integer totalMemberCount;   // 会员总数

    // 2. 折线图数据 (近7天)
    private List<String> dateList;      // 日期数组 ['1-20', '1-21'...]
    private List<BigDecimal> salesList; // 销售额数组 [100.00, 200.00...]
}