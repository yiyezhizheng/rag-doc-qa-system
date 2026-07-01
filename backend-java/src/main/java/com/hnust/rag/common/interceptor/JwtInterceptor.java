package com.hnust.rag.common.interceptor;

import com.hnust.rag.common.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        
        // 如果没有token，直接放行（允许匿名访问的接口会在后续处理）
        if (token == null || token.isEmpty()) {
            return true;
        }

        // 验证token并获取用户ID
        try {
            Long userId = jwtUtils.getUserIdFromToken(token);
            // 将用户ID存入request，供后续控制器使用
            request.setAttribute("userId", userId);
            return true;
        } catch (Exception e) {
            // token无效，返回错误响应
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            Map<String, Object> error = new HashMap<>();
            error.put("code", 401);
            error.put("message", "Token无效或已过期");
            
            response.getWriter().write(objectMapper.writeValueAsString(error));
            return false;
        }
    }
}