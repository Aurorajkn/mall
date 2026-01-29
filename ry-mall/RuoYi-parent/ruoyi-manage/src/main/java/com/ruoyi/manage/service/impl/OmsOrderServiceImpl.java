package com.ruoyi.manage.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.manage.domain.OmsOrderItem;
import com.ruoyi.manage.mapper.OmsOrderMapper;
import com.ruoyi.manage.domain.OmsOrder;
import com.ruoyi.manage.service.IOmsOrderService;

/**
 * 订单信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
@Service
public class OmsOrderServiceImpl implements IOmsOrderService 
{
    @Autowired
    private OmsOrderMapper omsOrderMapper;

    /**
     * 查询订单信息
     * 
     * @param id 订单信息主键
     * @return 订单信息
     */
    @Override
    public OmsOrder selectOmsOrderById(Long id)
    {
        return omsOrderMapper.selectOmsOrderById(id);
    }

    /**
     * 查询订单信息列表
     * 
     * @param omsOrder 订单信息
     * @return 订单信息
     */
    @Override
    public List<OmsOrder> selectOmsOrderList(OmsOrder omsOrder)
    {
        return omsOrderMapper.selectOmsOrderList(omsOrder);
    }

    /**
     * 新增订单信息
     * 
     * @param omsOrder 订单信息
     * @return 结果
     */
    @Transactional
    @Override
    public int insertOmsOrder(OmsOrder omsOrder)
    {
        omsOrder.setCreateTime(DateUtils.getNowDate());
        int rows = omsOrderMapper.insertOmsOrder(omsOrder);
        insertOmsOrderItem(omsOrder);
        return rows;
    }

    /**
     * 修改订单信息
     * 
     * @param omsOrder 订单信息
     * @return 结果
     */
    @Transactional
    @Override
    public int updateOmsOrder(OmsOrder omsOrder)
    {
        omsOrderMapper.deleteOmsOrderItemByOrderId(omsOrder.getId());
        insertOmsOrderItem(omsOrder);
        return omsOrderMapper.updateOmsOrder(omsOrder);
    }

    /**
     * 批量删除订单信息
     * 
     * @param ids 需要删除的订单信息主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteOmsOrderByIds(Long[] ids)
    {
        omsOrderMapper.deleteOmsOrderItemByOrderIds(ids);
        return omsOrderMapper.deleteOmsOrderByIds(ids);
    }

    /**
     * 删除订单信息信息
     * 
     * @param id 订单信息主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteOmsOrderById(Long id)
    {
        omsOrderMapper.deleteOmsOrderItemByOrderId(id);
        return omsOrderMapper.deleteOmsOrderById(id);
    }

    /**
     * 新增订单详情信息
     * 
     * @param omsOrder 订单信息对象
     */
    public void insertOmsOrderItem(OmsOrder omsOrder)
    {
        List<OmsOrderItem> omsOrderItemList = omsOrder.getOmsOrderItemList();
        Long id = omsOrder.getId();
        if (StringUtils.isNotNull(omsOrderItemList))
        {
            List<OmsOrderItem> list = new ArrayList<OmsOrderItem>();
            for (OmsOrderItem omsOrderItem : omsOrderItemList)
            {
                omsOrderItem.setOrderId(id);
                list.add(omsOrderItem);
            }
            if (list.size() > 0)
            {
                omsOrderMapper.batchOmsOrderItem(list);
            }
        }
    }
}
