package com.ruoyi.manage.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.manage.mapper.PmsProductMapper;
import com.ruoyi.manage.domain.PmsProduct;
import com.ruoyi.manage.service.IPmsProductService;

/**
 * 商品信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
@Service
public class PmsProductServiceImpl implements IPmsProductService 
{
    @Autowired
    private PmsProductMapper pmsProductMapper;

    /**
     * 查询商品信息
     * 
     * @param id 商品信息主键
     * @return 商品信息
     */
    @Override
    public PmsProduct selectPmsProductById(Long id)
    {
        return pmsProductMapper.selectPmsProductById(id);
    }

    /**
     * 查询商品信息列表
     * 
     * @param pmsProduct 商品信息
     * @return 商品信息
     */
    @Override
    public List<PmsProduct> selectPmsProductList(PmsProduct pmsProduct)
    {
        return pmsProductMapper.selectPmsProductList(pmsProduct);
    }

    /**
     * 新增商品信息
     * 
     * @param pmsProduct 商品信息
     * @return 结果
     */
    @Override
    public int insertPmsProduct(PmsProduct pmsProduct)
    {
        pmsProduct.setCreateTime(DateUtils.getNowDate());
        return pmsProductMapper.insertPmsProduct(pmsProduct);
    }

    /**
     * 修改商品信息
     * 
     * @param pmsProduct 商品信息
     * @return 结果
     */
    @Override
    public int updatePmsProduct(PmsProduct pmsProduct)
    {
        return pmsProductMapper.updatePmsProduct(pmsProduct);
    }

    /**
     * 批量删除商品信息
     * 
     * @param ids 需要删除的商品信息主键
     * @return 结果
     */
    @Override
    public int deletePmsProductByIds(Long[] ids)
    {
        return pmsProductMapper.deletePmsProductByIds(ids);
    }

    /**
     * 删除商品信息信息
     * 
     * @param id 商品信息主键
     * @return 结果
     */
    @Override
    public int deletePmsProductById(Long id)
    {
        return pmsProductMapper.deletePmsProductById(id);
    }
}
