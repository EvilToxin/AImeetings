package com.eviltoxin.filter;

import com.eviltoxin.config.JwtProperties;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 检查白名单
        String uri = request.getRequestURI();
        if (jwtProperties.getWhiteList() != null) {
            for (String path : jwtProperties.getWhiteList()) {
                // 支持简单的通配符匹配
                if (path.endsWith("/**")) {
                    String prefix = path.substring(0, path.length() - 3);
                    if (uri.startsWith(prefix)) {
                        filterChain.doFilter(request, response);
                        return;
                    }
                } else if (uri.equals(path)) {
                    filterChain.doFilter(request, response);
                    return;
                }
            }
        }

        // 从请求头获取Token
        String token = request.getHeader("Authorization");

        // Token不存在或格式不正确，直接放行
        if (token == null || !token.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 去掉 "Bearer " 前缀
        token = token.substring(7);

        // 验证Token并提取userId
        try {
            if (!JwtUtil.validateToken(jwtProperties.getUserSecret(), token)) {
                // Token无效，直接放行（由后续权限控制处理）
                filterChain.doFilter(request, response);
                return;
            }

            // 提取userId并存入ThreadLocal
            Long userId = JwtUtil.getUserIdFromToken(jwtProperties.getUserSecret(), token);
            BaseContext.setCurrentId(userId);

            // 存到 Spring Security 上下文
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, new ArrayList<>());
            SecurityContextHolder.getContext().setAuthentication(authentication);


        } catch (Exception e) {
            // 解析异常，直接放行
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 放行请求
            filterChain.doFilter(request, response);
        } finally {
            // 请求结束后清理ThreadLocal
            BaseContext.removeCurrentId();
        }
    }
}
