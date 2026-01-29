package com.ruoyi.manage.mapper;

import java.util.List;
import com.ruoyi.manage.domain.OmsOrder;
import com.ruoyi.manage.domain.OmsOrderItem;

/**
 * 订单信息Mapper接口
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
public interface OmsOrderMapper 
{
    /**
     * 查询订单信息
     * 
     * @param id 订单信息主键
     * @return 订单信息
     */
    public OmsOrder selectOmsOrderById(Long id);

    /**
     * 查询订单信息列表
     * 
     * @param omsOrder 订单信息
     * @return 订单信息集合
     */
    public List<OmsOrder> selectOmsOrderList(OmsOrder omsOrder);

    /**
     * 新增订单信息
     * 
     * @param omsOrder 订单信息
     * @return 结果
     */
    public int insertOmsOrder(OmsOrder omsOrder);

    /**
     * 修改订单信息
     * 
     * @param omsOrder 订单信息
     * @return 结果
     */
    public int updateOmsOrder(OmsOrder omsOrder);

    /**
     * 删除订单信息
     * 
     * @param id 订单信息主键
     * @return 结果
     */
    public int deleteOmsOrderById(Long id);

    /**
     * 批量删除订单信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOmsOrderByIds(Long[] ids);

    /**
     * 批量删除订单详情
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOmsOrderItemByOrderIds(Long[] ids);
    
    /**
     * 批量新增订单详情
     * 
     * @param omsOrderItemList 订单详情列表
     * @return 结果
     */
    public int batchOmsOrderItem(List<OmsOrderItem> omsOrderItemList);
    

    /**
     * 通过订单信息主键删除订单详情信息
     * 
     * @param id 订单信息ID
     * @return 结果
     */
    public int deleteOmsOrderItemByOrderId(Long id);

    /**
     * 查询今日订单数
     * 
     * @return 今日订单数
     */
    public Integer selectTodayOrderCount();

    /**
     * 查询今日销售额
     * 
     * @return 今日销售额
     */
    public java.math.BigDecimal selectTodaySales();

    /**
     * 查询指定日期的销售额
     * 
     * @param date 日期
     * @return 销售额
     */
    public java.math.BigDecimal selectSalesByDate(String date);
}
