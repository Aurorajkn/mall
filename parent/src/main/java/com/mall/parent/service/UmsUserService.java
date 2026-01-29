package com.mall.parent.service;

import com.mall.parent.entity.UmsUser;

import java.util.List;
import java.util.Map;

public interface UmsUserService {

    /*
    * 用户注册
    * @param umsUser
    * @return
    * */
    void resigister(UmsUser umsUser);

    /*
    * 用户登录
    * @param username 用户名
    * @param password 密码
    * @param code 验证码
    * @param uuid 验证码UUID
    * @return token
    * */
    String login(String username, String password, String code, String uuid);

    /*
    * 获取用户信息
    * @param userId 用户ID
    * */
    UmsUser getUserInfo(Long userId);

    /*
    * 修改用户信息
    * @param umsUser
    * */
    void updateById(UmsUser umsUser);

    List<Map<Integer, Integer>> getUserOrderNum(Long userId);
}
