package com.library.config;

import com.library.common.SessionUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录与权限拦截。
 * - /reader/** 必须登录（读者或管理员）；
 * - /admin/**  必须登录且角色为 admin；
 * - 其余页面（浏览、登录、注册、静态资源）放行。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();

        // 管理员专属路径
        if (path.startsWith("/admin/")) {
            if (!SessionUtil.isLogin(request.getSession())) {
                response.sendRedirect("/login");
                return false;
            }
            if (!SessionUtil.isAdmin(request.getSession())) {
                response.sendError(403, "无管理员权限");
                return false;
            }
            return true;
        }

        // 读者专属路径（我的借阅等）
        if (path.startsWith("/reader/")) {
            if (!SessionUtil.isLogin(request.getSession())) {
                response.sendRedirect("/login");
                return false;
            }
            return true;
        }

        return true;
    }
}
