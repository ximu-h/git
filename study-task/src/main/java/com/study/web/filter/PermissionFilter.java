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
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 权限过滤器：按 URL 前缀映射权限编码，权限集合在登录时写入 Session。
 * 权限不足返回 403，避免仅靠隐藏菜单造成的越权。
 */
public class PermissionFilter implements Filter {

    private static final Map<String, String> RULES = new LinkedHashMap<>();

    static {
        RULES.put("/admin/dashboard", "admin:dashboard");
        RULES.put("/admin/users", "admin:user");
        RULES.put("/admin/roles", "admin:role");
        RULES.put("/admin/notices", "admin:notice");
        RULES.put("/admin/templates", "admin:course");
        RULES.put("/admin/logs", "admin:log");
        RULES.put("/teacher/tasks", "task:publish");
        RULES.put("/teacher/courses", "course:manage");
        RULES.put("/teacher/notices", "notice:publish");
        RULES.put("/review", "task:review");
        RULES.put("/tasks", "task:manage");
        RULES.put("/courses", "course:view");
        RULES.put("/pomodoro", "pomodoro:use");
        RULES.put("/stats", "stats:view");
        RULES.put("/profile", "profile:manage");
    }

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        String required = requiredPermission(path);
        if (required == null) {
            chain.doFilter(request, response);
            return;
        }
        Set<String> permissions = (Set<String>) req.getSession().getAttribute(WebUtils.SESSION_PERMISSIONS);
        if (permissions == null || !permissions.contains(required)) {
            if ("XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"ok\":false,\"message\":\"没有执行该操作的权限\"}");
            } else {
                req.setAttribute("errorCode", HttpServletResponse.SC_FORBIDDEN);
                req.setAttribute("errorTitle", "权限不足");
                req.setAttribute("errorMessage", "当前账号没有访问该功能的权限（需要权限：" + required + "）。");
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
            }
            return;
        }
        chain.doFilter(request, response);
    }

    private String requiredPermission(String path) {
        for (Map.Entry<String, String> rule : RULES.entrySet()) {
            if (path.equals(rule.getKey()) || path.startsWith(rule.getKey() + "/")) {
                return rule.getValue();
            }
        }
        return null;
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
