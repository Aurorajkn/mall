package com.ruoyi.manage.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.TreeEntity;

/**
 * 商品分类对象 pms_category
 * 
 * @author jkn
 * @date 2026-01-20
 */
public class PmsCategory extends TreeEntity
{
    private static final long serialVersionUID = 1L;

    /** 分类ID */
    private Long id;

    /** 分类名称 */
    @Excel(name = "分类名称")
    private String name;

    /** 菜单图标 */
    @Excel(name = "菜单图标")
    private String icon;

    /** 分类广告图 */
    private String bannerUrl;

    /** 分类级别：0-&gt;1级；1-&gt;2级；2-&gt;3级 */
    @Excel(name = "分类级别：0-&gt;1级；1-&gt;2级；2-&gt;3级")
    private Long level;

    /** 排序值 */
    @Excel(name = "排序值")
    private Long sort;

    /** 是否显示在导航栏：0-&gt;否；1-&gt;是 */
    @Excel(name = "是否显示在导航栏：0-&gt;否；1-&gt;是")
    private Long navStatus;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setName(String name) 
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }

    public void setIcon(String icon) 
    {
        this.icon = icon;
    }

    public String getIcon() 
    {
        return icon;
    }

    public void setBannerUrl(String bannerUrl) 
    {
        this.bannerUrl = bannerUrl;
    }

    public String getBannerUrl() 
    {
        return bannerUrl;
    }

    public void setLevel(Long level) 
    {
        this.level = level;
    }

    public Long getLevel() 
    {
        return level;
    }

    public void setSort(Long sort) 
    {
        this.sort = sort;
    }

    public Long getSort() 
    {
        return sort;
    }

    public void setNavStatus(Long navStatus) 
    {
        this.navStatus = navStatus;
    }

    public Long getNavStatus() 
    {
        return navStatus;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("parentId", getParentId())
            .append("name", getName())
            .append("icon", getIcon())
            .append("bannerUrl", getBannerUrl())
            .append("level", getLevel())
            .append("sort", getSort())
            .append("navStatus", getNavStatus())
            .toString();
    }
}
