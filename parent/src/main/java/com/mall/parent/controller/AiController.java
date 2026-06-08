package com.mall.parent.controller;

import cn.hutool.core.map.MapUtil;
import com.mall.parent.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/chat")
    public Object chat(@RequestBody Map<String, Object> requestMap) {
        // 1. 获取前端传来的参数
        Long userId = MapUtil.getLong(requestMap, "userId", 0L);
        String message = MapUtil.getStr(requestMap, "message", "");

        // 2. 调用AiService与Python AI服务通信
        String aiReply = aiService.chatWithAi(userId, message);

        // 3. 返回结果给前端
        return MapUtil.builder()
                .put("code", 200)
                .put("message", "success")
                .put("data", aiReply)
                .build();
    }
}