package com.study.web.servlet;

import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.OperationLog;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 操作日志查询与清理，仅管理员可见。
 */
@WebServlet(name = "adminLogServlet", urlPatterns = "/admin/logs/*")
public class AdminLogServlet extends BaseServlet {

    private static final List<String> MODULES = List.of(
            "认证", "任务", "标签", "审核", "课程", "专注", "个人中心", "用户管理", "角色权限", "公告管理", "课程模板", "操作日志", "系统");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        if (!path.isEmpty() && !"/".equals(path)) {
            notFound(req, resp, "日志页面不存在：" + path);
            return;
        }
        String module = WebUtils.param(req, "module");
        String keyword = WebUtils.param(req, "keyword");
        int successValue = WebUtils.intParam(req, "success", -1);
        Integer success = successValue < 0 ? null : successValue;
        PageResult<OperationLog> page = app().logs().page(module, keyword, success, page(req), size(req, 15));
        req.setAttribute("page", page);
        req.setAttribute("module", module);
        req.setAttribute("keyword", keyword);
        req.setAttribute("success", success);
        req.setAttribute("modules", MODULES);
        req.setAttribute("todayCount", app().logs().countToday());
        req.setAttribute("totalCount", app().logs().countAll());
        render(req, resp, "admin/logs");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/clean".equals(path(req))) {
            notFound(req, resp, "日志操作不存在：" + path(req));
            return;
        }
        int days = WebUtils.intParam(req, "days", 30);
        int removed = app().logs().cleanBefore(days);
        flash(req, "success", "已清理 " + removed + " 条早于 " + Math.max(days, 7) + " 天的日志");
        redirect(req, resp, "/admin/logs");
    }
}
