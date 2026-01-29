package com.mall.parent.controller;


import com.mall.parent.common.Result;
import com.mall.parent.common.UserContext;
import com.mall.parent.common.BusinessException;
import com.mall.parent.entity.UmsUser;
import com.mall.parent.service.UmsUserService;
import com.mall.parent.utils.AliOSSUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Map;


// 用户管理
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class UmsUserController {

    private final UmsUserService umsUserService;
    private final AliOSSUtils aliOSSUtils;

    @PostMapping("/register")
    public Result<String> UserResigister(@RequestBody UmsUser umsUser){
        log.info("用户注册");
        umsUserService.resigister(umsUser);
        return Result.success("注册成功");
    }

    // 登录请求参数
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
        private String code;
        private String uuid;
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest loginRequest){
        log.info("用户登录");
        String token = umsUserService.login(
                loginRequest.getUsername(),
                loginRequest.getPassword(),
                loginRequest.getCode(),
                loginRequest.getUuid()
        );
        return Result.success(token);
    }

    @GetMapping("/info")
    public Result<UmsUser> getUserInfo(){
        log.info("获取用户信息");
        Long userId = UserContext.getUserId();
        return Result.success(umsUserService.getUserInfo(userId));
    }

    @PutMapping("/info")
    public Result<String> updateUserInfo(@RequestBody UmsUser umsUser){
        log.info("更新用户信息");
        Long userId = UserContext.getUserId();
        umsUser.setId(userId);
        // 确保不会更新用户名和密码
        umsUser.setUsername(null);
        umsUser.setPassword(null);
        umsUserService.updateById(umsUser);
        return Result.success("保存成功");
    }
    
    /**
     * 修改密码
     */
    @Data
    public static class UpdatePasswordRequest {
        private String oldPassword;
        private String newPassword;
        private String confirmPassword;
    }
    
    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody UpdatePasswordRequest request){
        log.info("修改密码");
        Long userId = UserContext.getUserId();
        UmsUser user = umsUserService.getUserInfo(userId);
        
        // 验证旧密码
        String oldPassword = DigestUtils.md5DigestAsHex(request.getOldPassword().getBytes());
        if (!oldPassword.equals(user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 验证新密码和确认密码
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入密码不一致");
        }
        
        // 更新密码
        UmsUser updateUser = new UmsUser();
        updateUser.setId(userId);
        updateUser.setPassword(DigestUtils.md5DigestAsHex(request.getNewPassword().getBytes()));
        umsUserService.updateById(updateUser);
        
        return Result.success("密码修改成功");
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        log.info("上传头像");
        // 使用阿里云OSS工具类上传文件
        String avatarUrl = aliOSSUtils.upload(file);
        
        // 更新当前用户的头像URL
        Long userId = UserContext.getUserId();
        UmsUser updateUser = new UmsUser();
        updateUser.setId(userId);
        updateUser.setAvatar(avatarUrl);
        umsUserService.updateById(updateUser);
        
        return Result.success(avatarUrl);
    }


    @GetMapping("/num")
    public Result<List<Map<Integer, Integer>>> getUserOrderNum(){
        Long userId = UserContext.getUserId();
        List<Map<Integer, Integer>> list =umsUserService.getUserOrderNum(userId);
        return Result.success(list);
    }

}
