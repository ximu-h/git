package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.Notice;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台公告管理：发布、编辑、置顶与删除。
 */
@WebServlet(name = "adminNoticeServlet", urlPatterns = "/admin/notices/*")
public class AdminNoticeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        switch (path) {
            case "", "/" -> list(req, resp);
            case "/new" -> render(req, resp, "admin/notice-form");
            case "/edit" -> {
                long id = WebUtils.requiredLong(req, "id", "公告");
                Notice notice = app().notices().find(id);
                if (notice == null) {
                    flash(req, "error", "公告不存在");
                    redirect(req, resp, "/admin/notices");
                    return;
                }
                req.setAttribute("notice", notice);
                render(req, resp, "admin/notice-form");
            }
            default -> notFound(req, resp, "公告页面不存在：" + path);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        int statusValue = WebUtils.intParam(req, "status", -1);
        Integer status = statusValue < 0 ? null : statusValue;
        PageResult<Notice> page = app().notices().page(keyword, status, page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        render(req, resp, "admin/notices");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "/save" -> {
                    Long id = WebUtils.longParam(req, "id");
                    app().notices().save(id, WebUtils.param(req, "title"),
                            WebUtils.param(req, "content"), WebUtils.param(req, "type", "SYSTEM"),
                            "1".equals(WebUtils.param(req, "pinned")),
                            "1".equals(WebUtils.param(req, "published")),
                            currentUser(req).getId());
                    flash(req, "success", id == null ? "公告已发布" : "公告已更新");
                    redirect(req, resp, "/admin/notices");
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "公告");
                    app().notices().delete(id);
                    flash(req, "success", "公告已删除");
                    redirect(req, resp, "/admin/notices");
                }
                default -> notFound(req, resp, "公告操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            if ("/save".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/admin/notices/edit?id=" + id);
            } else {
                redirect(req, resp, "/admin/notices");
            }
        }
    }
}
