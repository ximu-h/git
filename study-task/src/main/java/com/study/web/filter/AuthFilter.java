package com.study.web.filter;

import com.study.common.WebUtils;
import com.study.entity.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * 登录鉴权过滤器：未登录用户只能访问登录、注册与静态资源。
 */
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PREFIXES = Set.of(
            "/login", "/register", "/assets/", "/favicon.ico", "/error");

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        User user = (User) req.getSession().getAttribute(WebUtils.SESSION_USER);
        if (user == null) {
            if (isAjax(req)) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"ok\":false,\"message\":\"登录已失效，请重新登录\"}");
            } else {
                String target = req.getRequestURI().substring(req.getContextPath().length());
                if (req.getQueryString() != null) {
                    target += "?" + req.getQueryString();
                }
                resp.sendRedirect(req.getContextPath() + "/login?redirect="
                        + URLEncoder.encode(target, StandardCharsets.UTF_8));
            }
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isPublic(String path) {
        if ("/".equals(path)) {
            return false;
        }
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
