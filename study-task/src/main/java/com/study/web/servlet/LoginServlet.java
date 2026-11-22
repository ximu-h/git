package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录：GET 展示登录页，POST 校验账号密码并重建 Session（防会话固定攻击）。
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, "/home");
            return;
        }
        req.setAttribute("redirect", WebUtils.safeRedirect(req.getParameter("redirect"), ""));
        render(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtils.param(req, "username");
        String password = WebUtils.param(req, "password");
        String target = WebUtils.safeRedirect(req.getParameter("redirect"), "");
        try {
            AuthService.LoginResult result = app().auth().login(username, password);
            HttpSession old = req.getSession(false);
            String csrf = old == null ? null : (String) old.getAttribute(WebUtils.SESSION_CSRF);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(WebUtils.SESSION_USER, result.user());
            session.setAttribute(WebUtils.SESSION_PERMISSIONS, result.permissions());
            if (csrf != null) {
                session.setAttribute(WebUtils.SESSION_CSRF, csrf);
            }
            WebUtils.flash(req, "success", "欢迎回来，" + result.user().getRealName() + "！");
            if (target.isEmpty()) {
                redirect(req, resp, "/home");
            } else {
                redirect(req, resp, target);
            }
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("redirect", target);
            render(req, resp, "login");
        }
    }

    @Override
    public String getServletInfo() {
        return "登录 Servlet";
    }
}
