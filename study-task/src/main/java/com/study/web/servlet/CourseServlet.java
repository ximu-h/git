package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.entity.Course;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生课程表：周视图、课程增删改以及公共模板一键套用。
 */
@WebServlet(name = "courseServlet", urlPatterns = "/courses/*")
public class CourseServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        switch (path) {
            case "", "/" -> list(req, resp, user);
            case "/new" -> form(req, resp, user, null);
            case "/edit" -> form(req, resp, user, WebUtils.requiredLong(req, "id", "课程"));
            default -> notFound(req, resp, "课程页面不存在：" + path);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        List<Course> courses = app().courses().listOf(user.getId());
        Map<Integer, List<Course>> byDay = new LinkedHashMap<>();
        for (int day = 1; day <= 7; day++) {
            byDay.put(day, new ArrayList<>());
        }
        for (Course course : courses) {
            byDay.computeIfAbsent(course.getDayOfWeek(), key -> new ArrayList<>()).add(course);
        }
        req.setAttribute("courses", courses);
        req.setAttribute("coursesByDay", byDay);
        req.setAttribute("templates", app().courses().templates());
        render(req, resp, "courses");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, User user, Long id)
            throws ServletException, IOException {
        Course course = null;
        if (id != null) {
            course = app().courses().find(id);
            if (course == null || course.getStudentId() != user.getId()) {
                flash(req, "error", "课程不存在或无权修改");
                redirect(req, resp, "/courses");
                return;
            }
        }
        req.setAttribute("course", course);
        req.setAttribute("templates", app().courses().templates());
        render(req, resp, "course-form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "/save" -> {
                    Long id = WebUtils.longParam(req, "id");
                    app().courses().save(user.getId(), id, WebUtils.param(req, "name"),
                            WebUtils.param(req, "teacher"), WebUtils.param(req, "location"),
                            WebUtils.intParam(req, "dayOfWeek", 0),
                            WebUtils.intParam(req, "startSection", 0),
                            WebUtils.intParam(req, "endSection", 0),
                            WebUtils.param(req, "weeks"), WebUtils.param(req, "color", "#5b7cfa"));
                    flash(req, "success", id == null ? "课程已添加到课表" : "课程已更新");
                    redirect(req, resp, "/courses");
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "课程");
                    app().courses().delete(id, user.getId());
                    flash(req, "success", "课程已删除");
                    redirect(req, resp, "/courses");
                }
                case "/apply-template" -> {
                    long templateId = WebUtils.requiredLong(req, "templateId", "课程模板");
                    app().courses().applyTemplate(templateId, user.getId());
                    flash(req, "success", "已套用课程模板");
                    redirect(req, resp, "/courses");
                }
                default -> notFound(req, resp, "课程操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            if ("/save".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/courses/edit?id=" + id);
            } else {
                redirect(req, resp, "/courses");
            }
        }
    }
}
