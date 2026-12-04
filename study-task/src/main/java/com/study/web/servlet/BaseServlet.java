package com.study.web.servlet;

import com.study.common.WebUtils;
import com.study.entity.User;
import com.study.web.AppContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet 基类：集中提供 AppContext、当前用户、转发、Flash 等常用能力。
 */
public abstract class BaseServlet extends HttpServlet {

    protected AppContext app() {
        return (AppContext) getServletContext().getAttribute(AppContext.ATTRIBUTE);
    }

    protected User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute(WebUtils.SESSION_USER);
    }

    protected String path(HttpServletRequest req) {
        String path = req.getPathInfo();
        return path == null ? "" : path;
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        WebUtils.forward(req, resp, view);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        WebUtils.redirect(req, resp, path);
    }

    protected void flash(HttpServletRequest req, String type, String message) {
        WebUtils.flash(req, type, message);
    }

    protected int page(HttpServletRequest req) {
        return WebUtils.pageParam(req);
    }

    protected int size(HttpServletRequest req, int defaultSize) {
        return WebUtils.sizeParam(req, defaultSize);
    }

    protected void notFound(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("errorCode", HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("errorTitle", "页面未找到");
        req.setAttribute("errorMessage", message);
        render(req, resp, "error");
    }
}
