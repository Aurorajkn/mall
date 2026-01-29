package com.mall.parent.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mall.parent.common.BusinessException;
import com.mall.parent.common.JwtUtil;
import com.mall.parent.entity.UmsUser;
import com.mall.parent.mapper.UserMapper;
import com.mall.parent.service.UmsUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@Service
public class UmsUserServiceImpl implements UmsUserService  {

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;

    @Autowired
    public UmsUserServiceImpl(UserMapper userMapper, StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void resigister(UmsUser umsUser) {
        // 已存在:用户名，密码，二次密码
        // 1. 校验参数
        if(umsUser.getUsername() == null){
            throw new BusinessException("用户名不能为空");
        }
        if(umsUser.getPassword() == null){
            throw new BusinessException("密码不能为空");
        }
        if(umsUser.getConfirmPassword() == null){
            throw new BusinessException("二次密码不能为空");
        }
        if(!umsUser.getPassword().equals(umsUser.getConfirmPassword())){
            throw new BusinessException("两次密码不一致");
        }
        // 2.查询用户名,用户名是唯一的
        QueryWrapper<UmsUser> wrapper = new QueryWrapper<>();
        wrapper.eq("username", umsUser.getUsername());
        UmsUser user = userMapper.selectOne(wrapper);
        if(user != null){
            throw new BusinessException("用户名已存在");
        }
        // 3.设置默认值
        umsUser.setStatus(1);
        umsUser.setGender(3); // 3表示保密
        umsUser.setCreateTime(LocalDateTime.now());
        umsUser.setNickname("用户"+ (int)(Math.random()*10000) ); // 设置一个随机数
        // 设置默认头像
        umsUser.setAvatar("https://aurorajkn.oss-cn-chengdu.aliyuncs.com/%E7%94%A8%E6%88%B7.png");
        // 密码加密
        String pd = DigestUtils.md5DigestAsHex(umsUser.getPassword().getBytes());
        umsUser.setPassword(pd);
        // 4.插入数据库
        userMapper.insert(umsUser);
    }

    @Override
    public String login(String username, String password, String code, String uuid) {
        // 1. 验证验证码
        if (code == null || code.isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }
        if (uuid == null || uuid.isEmpty()) {
            throw new BusinessException("验证码UUID不能为空");
        }
        // 从Redis获取验证码
        String redisKey = "captcha_codes:" + uuid;
        String captchaCode = redisTemplate.opsForValue().get(redisKey);
        if (captchaCode == null) {
            throw new BusinessException("验证码已过期，请刷新重试");
        }
        // 验证验证码是否正确
        if (!code.equalsIgnoreCase(captchaCode)) {
            throw new BusinessException("验证码错误");
        }
        // 验证码验证通过后，删除Redis中的验证码
        redisTemplate.delete(redisKey);

        // 2. 验证用户
        if (username == null || username.isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        // 根据用户名查询用户
        QueryWrapper<UmsUser> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        UmsUser user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        // 验证密码
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        // 验证用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("用户已被禁用");
        }

        // 3. 使用JWT生成Token
        return JwtUtil.generateToken(user.getId());
    }



    @Override
    public UmsUser getUserInfo(Long userId) {
        if(userId == null){
            throw new BusinessException("用户ID不能为空");
        }
        return userMapper.selectById(userId);
    }


    @Override
    public void updateById(UmsUser umsUser) {
        if (umsUser== null){
            throw new BusinessException("用户信息不能为空");
        }
        userMapper.updateById(umsUser);
    }

    @Override
    public List<Map<Integer, Integer>> getUserOrderNum(Long userId) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return userMapper.getUserOrderStatusCount(userId);
    }
}
