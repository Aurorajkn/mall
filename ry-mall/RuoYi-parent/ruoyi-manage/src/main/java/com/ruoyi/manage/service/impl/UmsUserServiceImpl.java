package com.ruoyi.manage.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.manage.mapper.UmsUserMapper;
import com.ruoyi.manage.domain.UmsUser;
import com.ruoyi.manage.service.IUmsUserService;
import org.springframework.util.DigestUtils;

/**
 * 用户信息Service业务层处理
 * 
 * @author jkn
 * @date 2026-01-20
 */
@Service
@Slf4j
public class UmsUserServiceImpl implements IUmsUserService 
{
    @Autowired
    private UmsUserMapper umsUserMapper;

    /**
     * 查询用户信息
     * 
     * @param id 用户信息主键
     * @return 用户信息
     */
    @Override
    public UmsUser selectUmsUserById(Long id)
    {
        return umsUserMapper.selectUmsUserById(id);
    }

    /**
     * 查询用户信息列表
     * 
     * @param umsUser 用户信息
     * @return 用户信息
     */
    @Override
    public List<UmsUser> selectUmsUserList(UmsUser umsUser)
    {
        return umsUserMapper.selectUmsUserList(umsUser);
    }

    /**
     * 新增用户信息
     * 
     * @param umsUser 用户信息
     * @return 结果
     */
    @Override
    public int insertUmsUser(UmsUser umsUser)
    {
        log.info(umsUser.getPassword());
        String pd = DigestUtils.md5DigestAsHex(umsUser.getPassword().getBytes());
        umsUser.setPassword(pd);
        log.info(pd);
        if(umsUser.getAvatar()==null){
            umsUser.setAvatar("https://aurorajkn.oss-cn-chengdu.aliyuncs.com/%E7%94%A8%E6%88%B7.png");
        }
        umsUser.setCreateTime(DateUtils.getNowDate());
        return umsUserMapper.insertUmsUser(umsUser);
    }

    /**
     * 修改用户信息
     * 
     * @param umsUser 用户信息
     * @return 结果
     */
    @Override
    public int updateUmsUser(UmsUser umsUser)
    {
        // 如果密码不为空，则进行加密处理
        if (umsUser.getPassword() != null && !umsUser.getPassword().isEmpty()) {
            log.info(umsUser.getPassword());
            String pd = DigestUtils.md5DigestAsHex(umsUser.getPassword().getBytes());
            umsUser.setPassword(pd);
            log.info(pd);
        }
        return umsUserMapper.updateUmsUser(umsUser);
    }

    /**
     * 批量删除用户信息
     * 
     * @param ids 需要删除的用户信息主键
     * @return 结果
     */
    @Override
    public int deleteUmsUserByIds(Long[] ids)
    {
        return umsUserMapper.deleteUmsUserByIds(ids);
    }

    /**
     * 删除用户信息
     * 
     * @param id 用户信息主键
     * @return 结果
     */
    @Override
    public int deleteUmsUserById(Long id)
    {
        return umsUserMapper.deleteUmsUserById(id);
    }
    
    /**
     * 重置用户密码
     * 
     * @param id 用户信息主键
     * @return 结果
     */
    @Override
    public int resetPwd(Long id)
    {
        UmsUser umsUser = new UmsUser();
        umsUser.setId(id);
        // 重置密码为123456，并进行MD5加密
        String pd = DigestUtils.md5DigestAsHex("123456".getBytes());
        umsUser.setPassword(pd);
        return umsUserMapper.updateUmsUser(umsUser);
    }
}
