package com.mall.parent.interceptor;

import com.mall.parent.common.JwtUtil;
import com.mall.parent.common.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class TokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从 Header 获取 Token
        String token = request.getHeader("Authorization");
        
        // 2. 验证 Token
        if (token == null || token.isEmpty()) {
            response.setStatus(401); // 未授权
            return false;
        }

        // 3. 使用 JWT 验证 Token
        if (!JwtUtil.validateToken(token)) {
            response.setStatus(401); // 未授权
            return false;
        }

        // 4. 从 Token 中解析用户 ID
        Long userId = JwtUtil.getUserIdFromToken(token);

        // 5. 存入上下文
        UserContext.setUserId(userId);
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束，清理线程变量，防止内存泄漏
        UserContext.remove();
    }
}