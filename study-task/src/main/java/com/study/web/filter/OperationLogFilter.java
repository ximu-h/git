package com.study.web.filter;

import com.study.common.WebUtils;
import com.study.entity.OperationLog;
import com.study.entity.User;
import com.study.web.AppContext;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 操作日志监听（Filter 实现）：记录登录、任务流转、审核、后台维护等写操作。
 * 只记录非 GET 请求，避免把普通页面浏览写入日志；记录失败不影响业务响应。
 */
public class OperationLogFilter implements Filter {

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

        if (!shouldLog(req, path)) {
            chain.doFilter(request, response);
            return;
        }

        long started = System.currentTimeMillis();
        int status = 200;
        try {
            chain.doFilter(request, response);
            status = resp.getStatus();
        } catch (IOException | ServletException | RuntimeException ex) {
            status = 500;
            throw ex;
        } finally {
            int duration = (int) Math.min(Integer.MAX_VALUE, System.currentTimeMillis() - started);
            record(req, path, status, duration);
        }
    }

    private boolean shouldLog(HttpServletRequest req, String path) {
        if (path.startsWith("/assets/") || path.endsWith(".ico") || path.endsWith(".css")
                || path.endsWith(".js") || path.endsWith(".png") || path.endsWith(".jpg")) {
            return false;
        }
        return !"GET".equalsIgnoreCase(req.getMethod()) && !"HEAD".equalsIgnoreCase(req.getMethod());
    }

    private void record(HttpServletRequest req, String path, int status, int duration) {
        try {
            AppContext app = (AppContext) req.getServletContext().getAttribute(AppContext.ATTRIBUTE);
            if (app == null) {
                return;
            }
            User user = (User) req.getSession().getAttribute(WebUtils.SESSION_USER);
            OperationLog log = new OperationLog();
            if (user != null) {
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
                log.setRoleCode(user.getRoleCode());
            } else if ("/login".equals(path)) {
                log.setUsername(WebUtils.param(req, "username", "匿名"));
                log.setRoleCode("-");
            } else {
                log.setUsername("匿名");
                log.setRoleCode("-");
            }
            String[] moduleAction = resolve(path, req.getMethod());
            log.setModule(moduleAction[0]);
            log.setAction(moduleAction[1]);
            log.setMethod(req.getMethod());
            log.setUri(path);
            log.setParams(WebUtils.describeParams(req));
            log.setIp(WebUtils.clientIp(req));
            log.setStatusCode(status);
            boolean failed = status >= 400
                    || req.getAttribute("error") != null
                    || Boolean.TRUE.equals(req.getAttribute(WebUtils.FLASH_ERROR));
            log.setSuccess(failed ? 0 : 1);
            log.setDurationMs(duration);
            log.setCreateTime(LocalDateTime.now());
            app.logs().record(log);
        } catch (RuntimeException ex) {
            req.getServletContext().log("写操作日志失败: " + ex.getMessage(), ex);
        }
    }

    private String[] resolve(String path, String method) {
        switch (path) {
            case "/login": return new String[]{"认证", "登录系统"};
            case "/register": return new String[]{"认证", "注册账号"};
            case "/logout": return new String[]{"认证", "退出登录"};
            case "/tasks": return new String[]{"任务", "创建任务"};
            case "/tasks/edit": return new String[]{"任务", "修改任务"};
            case "/tasks/start": return new String[]{"任务", "开始任务"};
            case "/tasks/reopen": return new String[]{"任务", "重新开始任务"};
            case "/tasks/submit": return new String[]{"任务", "提交审核"};
            case "/tasks/withdraw": return new String[]{"任务", "撤回审核"};
            case "/tasks/cancel": return new String[]{"任务", "取消任务"};
            case "/tasks/delete": return new String[]{"任务", "删除任务"};
            case "/tasks/tags/create": return new String[]{"标签", "创建标签"};
            case "/tasks/tags/delete": return new String[]{"标签", "删除标签"};
            case "/review/approve": return new String[]{"审核", "审核通过"};
            case "/review/reject": return new String[]{"审核", "审核驳回"};
            case "/courses/save": return new String[]{"课程", "保存课程"};
            case "/courses/delete": return new String[]{"课程", "删除课程"};
            case "/courses/apply-template": return new String[]{"课程", "套用课程模板"};
            case "/teacher/tasks": return new String[]{"教师任务", "发布任务"};
            case "/teacher/tasks/edit": return new String[]{"教师任务", "修改发布任务"};
            case "/teacher/tasks/delete": return new String[]{"教师任务", "删除发布任务"};
            case "/teacher/courses/save": return new String[]{"教师课程", "保存学生课程"};
            case "/teacher/courses/delete": return new String[]{"教师课程", "删除学生课程"};
            case "/teacher/courses/apply-template": return new String[]{"教师课程", "套用课程模板"};
            case "/teacher/notices/save": return new String[]{"教师公告", "保存公告"};
            case "/teacher/notices/delete": return new String[]{"教师公告", "删除公告"};
            case "/pomodoro/start": return new String[]{"专注", "开始专注"};
            case "/pomodoro/finish": return new String[]{"专注", "完成专注"};
            case "/pomodoro/cancel": return new String[]{"专注", "取消专注"};
            case "/profile": return new String[]{"个人中心", "更新个人资料"};
            case "/profile/password": return new String[]{"个人中心", "修改密码"};
            case "/admin/users/create": return new String[]{"用户管理", "新增用户"};
            case "/admin/users/update": return new String[]{"用户管理", "修改用户"};
            case "/admin/users/toggle": return new String[]{"用户管理", "启用/停用用户"};
            case "/admin/users/reset-password": return new String[]{"用户管理", "重置密码"};
            case "/admin/roles/save": return new String[]{"角色权限", "保存角色权限"};
            case "/admin/notices/save": return new String[]{"公告管理", "保存公告"};
            case "/admin/notices/delete": return new String[]{"公告管理", "删除公告"};
            case "/admin/templates/save": return new String[]{"课程模板", "保存课程模板"};
            case "/admin/templates/delete": return new String[]{"课程模板", "删除课程模板"};
            case "/admin/logs/clean": return new String[]{"操作日志", "清理历史日志"};
            default: return new String[]{"系统", method + " " + path};
        }
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
