package com.ruoyi.manage.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.manage.mapper.PmsCategoryMapper;
import com.ruoyi.manage.domain.PmsCategory;
import com.ruoyi.manage.service.IPmsCategoryService;

/**
 * 商品分类Service业务层处理
 * 
 * @author jkn
 * @date 2026-01-20
 */
@Service
public class PmsCategoryServiceImpl implements IPmsCategoryService 
{
    @Autowired
    private PmsCategoryMapper pmsCategoryMapper;

    /**
     * 查询商品分类
     * 
     * @param id 商品分类主键
     * @return 商品分类
     */
    @Override
    public PmsCategory selectPmsCategoryById(Long id)
    {
        return pmsCategoryMapper.selectPmsCategoryById(id);
    }

    /**
     * 查询商品分类列表
     * 
     * @param pmsCategory 商品分类
     * @return 商品分类
     */
    @Override
    public List<PmsCategory> selectPmsCategoryList(PmsCategory pmsCategory)
    {
        return pmsCategoryMapper.selectPmsCategoryList(pmsCategory);
    }

    /**
     * 新增商品分类
     * 
     * @param pmsCategory 商品分类
     * @return 结果
     */
    @Override
    public int insertPmsCategory(PmsCategory pmsCategory)
    {
        return pmsCategoryMapper.insertPmsCategory(pmsCategory);
    }

    /**
     * 修改商品分类
     * 
     * @param pmsCategory 商品分类
     * @return 结果
     */
    @Override
    public int updatePmsCategory(PmsCategory pmsCategory)
    {
        return pmsCategoryMapper.updatePmsCategory(pmsCategory);
    }

    /**
     * 批量删除商品分类
     * 
     * @param ids 需要删除的商品分类主键
     * @return 结果
     */
    @Override
    public int deletePmsCategoryByIds(Long[] ids)
    {
        return pmsCategoryMapper.deletePmsCategoryByIds(ids);
    }

    /**
     * 删除商品分类信息
     * 
     * @param id 商品分类主键
     * @return 结果
     */
    @Override
    public int deletePmsCategoryById(Long id)
    {
        return pmsCategoryMapper.deletePmsCategoryById(id);
    }
}
