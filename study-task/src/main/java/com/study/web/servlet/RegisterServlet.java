package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 学生自助注册：注册成功后跳转登录页。
 */
@WebServlet(name = "registerServlet", urlPatterns = "/register")
public class RegisterServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, "/home");
            return;
        }
        render(req, resp, "register");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtils.param(req, "username");
        String password = WebUtils.param(req, "password");
        String confirm = WebUtils.param(req, "confirmPassword");
        String realName = WebUtils.param(req, "realName");
        String studentNo = WebUtils.param(req, "studentNo");
        String email = WebUtils.param(req, "email");
        try {
            app().auth().register(username, password, confirm, realName, studentNo, email);
            WebUtils.flash(req, "success", "注册成功，请使用新账号登录");
            redirect(req, resp, "/login");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("realName", realName);
            req.setAttribute("studentNo", studentNo);
            req.setAttribute("email", email);
            render(req, resp, "register");
        }
    }
}
