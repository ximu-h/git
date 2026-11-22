package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.entity.CourseTemplate;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 公共课程模板管理：管理员维护模板，学生可一键套用到自己的课表。
 */
@WebServlet(name = "adminTemplateServlet", urlPatterns = "/admin/templates/*")
public class AdminTemplateServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        switch (path) {
            case "", "/" -> {
                req.setAttribute("templates", app().courses().templates());
                render(req, resp, "admin/templates");
            }
            case "/new" -> render(req, resp, "admin/template-form");
            case "/edit" -> {
                long id = WebUtils.requiredLong(req, "id", "课程模板");
                CourseTemplate template = app().courses().templates().stream()
                        .filter(item -> item.getId() == id).findFirst().orElse(null);
                if (template == null) {
                    flash(req, "error", "课程模板不存在");
                    redirect(req, resp, "/admin/templates");
                    return;
                }
                req.setAttribute("template", template);
                render(req, resp, "admin/template-form");
            }
            default -> notFound(req, resp, "课程模板页面不存在：" + path);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "/save" -> {
                    Long id = WebUtils.longParam(req, "id");
                    app().courses().saveTemplate(id, WebUtils.param(req, "name"),
                            WebUtils.param(req, "teacher"), WebUtils.param(req, "location"),
                            WebUtils.intParam(req, "dayOfWeek", 0),
                            WebUtils.intParam(req, "startSection", 0),
                            WebUtils.intParam(req, "endSection", 0),
                            WebUtils.param(req, "weeks"), WebUtils.param(req, "color", "#5b7cfa"),
                            currentUser(req).getId());
                    flash(req, "success", id == null ? "课程模板已创建" : "课程模板已更新");
                    redirect(req, resp, "/admin/templates");
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "课程模板");
                    app().courses().deleteTemplate(id);
                    flash(req, "success", "课程模板已删除");
                    redirect(req, resp, "/admin/templates");
                }
                default -> notFound(req, resp, "课程模板操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            if ("/save".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/admin/templates/edit?id=" + id);
            } else {
                redirect(req, resp, "/admin/templates");
            }
        }
    }
}
