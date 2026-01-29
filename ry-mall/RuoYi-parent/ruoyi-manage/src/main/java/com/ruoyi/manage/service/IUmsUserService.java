package com.ruoyi.manage.service;

import java.util.List;
import com.ruoyi.manage.domain.UmsUser;

/**
 * 用户信息Service接口
 * 
 * @author jkn
 * @date 2026-01-20
 */
public interface IUmsUserService 
{
    /**
     * 查询用户信息
     * 
     * @param id 用户信息主键
     * @return 用户信息
     */
    public UmsUser selectUmsUserById(Long id);

    /**
     * 查询用户信息列表
     * 
     * @param umsUser 用户信息
     * @return 用户信息集合
     */
    public List<UmsUser> selectUmsUserList(UmsUser umsUser);

    /**
     * 新增用户信息
     * 
     * @param umsUser 用户信息
     * @return 结果
     */
    public int insertUmsUser(UmsUser umsUser);

    /**
     * 修改用户信息
     * 
     * @param umsUser 用户信息
     * @return 结果
     */
    public int updateUmsUser(UmsUser umsUser);

    /**
     * 批量删除用户信息
     * 
     * @param ids 需要删除的用户信息主键
     * @return 结果
     */
    public int deleteUmsUserByIds(Long[] ids);

    /**
     * 删除用户信息信息
     * 
     * @param id 用户信息主键
     * @return 结果
     */
    public int deleteUmsUserById(Long id);
    
    /**
     * 重置用户密码
     * 
     * @param id 用户信息主键
     * @return 结果
     */
    public int resetPwd(Long id);
}
