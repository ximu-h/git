package com.study.web.filter;

import com.study.common.WebUtils;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * CSRF 防护：为每个会话生成令牌，所有非 GET 请求必须携带 _csrf 参数或 X-CSRF-Token 头。
 */
public class CsrfFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String token = WebUtils.csrfToken(req);
        req.setAttribute("csrfToken", token);

        String method = req.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method)) {
            chain.doFilter(request, response);
            return;
        }

        String submitted = req.getParameter("_csrf");
        if (submitted == null || submitted.isBlank()) {
            submitted = req.getHeader("X-CSRF-Token");
        }
        if (!matches(token, submitted)) {
            if (isAjax(req)) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"ok\":false,\"message\":\"页面已过期，请刷新后重试\"}");
            } else {
                HttpSession session = req.getSession();
                session.setAttribute(WebUtils.FLASH, java.util.Map.of(
                        "type", "error", "message", "页面已过期或请求来源不合法，请刷新页面后重新操作"));
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean matches(String expected, String submitted) {
        if (submitted == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8));
    }

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"));
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
