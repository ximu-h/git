package com.study.web.servlet;

import com.study.entity.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 入口：按角色跳转到默认工作台。
 */
@WebServlet(name = "homeServlet", urlPatterns = "/home")
public class HomeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        if (user.isAdmin()) {
            redirect(req, resp, "/admin/dashboard");
        } else if (user.isTeacher()) {
            redirect(req, resp, "/review");
        } else {
            redirect(req, resp, "/tasks");
        }
    }
}
