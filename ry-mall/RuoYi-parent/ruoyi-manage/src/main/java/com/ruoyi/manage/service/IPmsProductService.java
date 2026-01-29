package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.PmsProduct;

/**
 * 商品信息Service接口
 * 
 * @author ruoyi
 * @date 2026-01-20
 */
public interface IPmsProductService 
{
    /**
     * 查询商品信息
     * 
     * @param id 商品信息主键
     * @return 商品信息
     */
    public PmsProduct selectPmsProductById(Long id);

    /**
     * 查询商品信息列表
     * 
     * @param pmsProduct 商品信息
     * @return 商品信息集合
     */
    public List<PmsProduct> selectPmsProductList(PmsProduct pmsProduct);

    /**
     * 新增商品信息
     * 
     * @param pmsProduct 商品信息
     * @return 结果
     */
    public int insertPmsProduct(PmsProduct pmsProduct);

    /**
     * 修改商品信息
     * 
     * @param pmsProduct 商品信息
     * @return 结果
     */
    public int updatePmsProduct(PmsProduct pmsProduct);

    /**
     * 批量删除商品信息
     * 
     * @param ids 需要删除的商品信息主键集合
     * @return 结果
     */
    public int deletePmsProductByIds(Long[] ids);

    /**
     * 删除商品信息信息
     * 
     * @param id 商品信息主键
     * @return 结果
     */
    public int deletePmsProductById(Long id);
}
