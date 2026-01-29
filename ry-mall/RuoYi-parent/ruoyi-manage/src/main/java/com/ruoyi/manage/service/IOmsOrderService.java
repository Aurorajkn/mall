package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.OmsOrder;

/**
 * 订单信息Service接口
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
public interface IOmsOrderService 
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
     * 批量删除订单信息
     * 
     * @param ids 需要删除的订单信息主键集合
     * @return 结果
     */
    public int deleteOmsOrderByIds(Long[] ids);

    /**
     * 删除订单信息信息
     * 
     * @param id 订单信息主键
     * @return 结果
     */
    public int deleteOmsOrderById(Long id);
}
