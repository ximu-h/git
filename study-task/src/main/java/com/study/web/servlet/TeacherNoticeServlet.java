package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.Notice;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 教师公告管理：发布、编辑并删除自己发布的公告。
 */
@WebServlet(name = "teacherNoticeServlet", urlPatterns = "/teacher/notices/*")
public class TeacherNoticeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        switch (path) {
            case "", "/" -> list(req, resp, user);
            case "/new" -> render(req, resp, "teacher/notice-form");
            case "/edit" -> {
                long id = WebUtils.requiredLong(req, "id", "公告");
                Notice notice = app().notices().findOwned(id, user.getId());
                if (notice == null) {
                    flash(req, "error", "公告不存在或不是由你发布");
                    redirect(req, resp, "/teacher/notices");
                    return;
                }
                req.setAttribute("notice", notice);
                render(req, resp, "teacher/notice-form");
            }
            default -> notFound(req, resp, "教师公告页面不存在：" + path);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        PageResult<Notice> page = app().notices().pageByPublisher(user.getId(), keyword,
                page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        render(req, resp, "teacher/notices");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "/save" -> {
                    Long id = WebUtils.longParam(req, "id");
                    if (id != null && app().notices().findOwned(id, user.getId()) == null) {
                        throw new BusinessException("公告不存在或不是由你发布");
                    }
                    app().notices().save(id, WebUtils.param(req, "title"),
                            WebUtils.param(req, "content"), WebUtils.param(req, "type", "SYSTEM"),
                            "1".equals(WebUtils.param(req, "pinned")),
                            "1".equals(WebUtils.param(req, "published")), user.getId());
                    flash(req, "success", id == null ? "公告已发布" : "公告已更新");
                    redirect(req, resp, "/teacher/notices");
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "公告");
                    app().notices().deleteOwned(id, user.getId());
                    flash(req, "success", "公告已删除");
                    redirect(req, resp, "/teacher/notices");
                }
                default -> notFound(req, resp, "教师公告操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            if ("/save".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/teacher/notices/edit?id=" + id);
            } else {
                redirect(req, resp, "/teacher/notices");
            }
        }
    }
}
