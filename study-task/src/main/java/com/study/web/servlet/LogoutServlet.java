package com.study.web.servlet;

import com.study.common.WebUtils;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 退出登录：只接受 POST，防止被第三方页面通过图片链接强制下线。
 */
@WebServlet(name = "logoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        HttpSession fresh = req.getSession(true);
        fresh.setAttribute(WebUtils.FLASH, java.util.Map.of("type", "success", "message", "已安全退出登录"));
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
