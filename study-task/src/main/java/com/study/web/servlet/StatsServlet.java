package com.study.web.servlet;

import com.study.common.WebUtils;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * 角色化统计：学生看个人完成/专注趋势，教师看审核趋势与排名，管理员看全局数据。
 */
@WebServlet(name = "statsServlet", urlPatterns = "/stats")
public class StatsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        int days = Math.min(30, Math.max(7, WebUtils.intParam(req, "days", 7)));
        req.setAttribute("days", days);
        String view;
        if (user.isAdmin()) {
            Map<String, Object> stats = app().stats().adminStats(days);
            req.setAttribute("stats", stats);
            req.setAttribute("logs", app().logs().recent(8));
            view = "stats-admin";
        } else if (user.isTeacher()) {
            Map<String, Object> stats = app().stats().teacherStats(user.getId(), days);
            req.setAttribute("stats", stats);
            view = "stats-teacher";
        } else {
            Map<String, Object> stats = app().stats().studentStats(user.getId(), days);
            req.setAttribute("stats", stats);
            view = "stats-student";
        }
        render(req, resp, view);
    }
}
