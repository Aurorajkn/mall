package com.mall.parent.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.mall.parent.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

// 验证码管理
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class CaptchaController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/captcha")
    public Result<Map<String, String>> getCaptcha() {
        log.info("获取验证码");
        // 1. 生成验证码图片 (宽120，高40，4个字符，干扰线数量)
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);

        // 2. 获取验证码文本 (例如 "AB12")
        String code = lineCaptcha.getCode();

        // 3. 生成一个唯一标识 UUID，用于让前端带回来标识是哪个用户的验证码
        String uuid = UUID.randomUUID().toString();

        // 4. 存入 Redis，有效期 5 分钟
        // Key 格式建议: captcha_codes:{uuid}
        String redisKey = "captcha_codes:" + uuid;
        redisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);

        // 5. 组装返回数据 (图片转为 Base64)
        Map<String, String> map = new HashMap<>();
        map.put("uuid", uuid);
        map.put("img", lineCaptcha.getImageBase64());

        return Result.success(map);
    }
}