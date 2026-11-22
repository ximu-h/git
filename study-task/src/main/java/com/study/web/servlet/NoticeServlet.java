package com.study.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 公告中心：展示管理员发布的公告，置顶优先。
 */
@WebServlet(name = "noticeServlet", urlPatterns = "/notices")
public class NoticeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("notices", app().notices().published(30));
        render(req, resp, "notices");
    }
}
