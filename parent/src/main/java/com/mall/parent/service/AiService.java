package com.mall.parent.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {

    // Python 服务的地址
    private static final String PYTHON_AI_URL = "http://localhost:8000/api/ai/chat";

    public String chatWithAi(Long userId, String message) {
        // 1. 组装请求参数
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("user_id", userId);
        paramMap.put("message", message);

        // 2. 使用 Hutool 发送 POST 请求给 Python
        String jsonResult = HttpUtil.post(PYTHON_AI_URL, JSONUtil.toJsonStr(paramMap));

        // 3. 解析 Python 返回的 JSON 结果
        JSONObject jsonObject = JSONUtil.parseObj(jsonResult);
        if (jsonObject.getInt("code") == 200) {
            return jsonObject.getStr("data");
        } else {
            return "抱歉，AI 服务开小差了~";
        }
    }
}