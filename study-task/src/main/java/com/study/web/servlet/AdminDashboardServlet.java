package com.study.web.servlet;

import com.study.web.listener.SessionListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理员看板：用户/任务/审核/专注全局指标、待审核队列与最近操作日志。
 */
@WebServlet(name = "adminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("stats", app().stats().adminStats(7));
        req.setAttribute("queue", app().reviews().pendingQueue(6));
        req.setAttribute("logs", app().logs().recent(8));
        req.setAttribute("onlineCount", SessionListener.current(getServletContext()));
        render(req, resp, "admin/dashboard");
    }
}
