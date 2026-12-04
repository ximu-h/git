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
 * 教师课程表维护：选择学生后对其课程表增删改查。学生端只读。
 */
@WebServlet(name = "teacherCourseServlet", urlPatterns = "/teacher/courses/*")
public class TeacherCourseServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        switch (path) {
            case "", "/" -> list(req, resp);
            case "/new" -> form(req, resp, null);
            case "/edit" -> form(req, resp, WebUtils.requiredLong(req, "id", "课程"));
            default -> notFound(req, resp, "教师课程页面不存在：" + path);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> students = app().users().students();
        Long studentId = WebUtils.longParam(req, "studentId");
        if (studentId == null && !students.isEmpty()) {
            studentId = students.get(0).getId();
        }
        User selected = studentId == null ? null : app().users().findById(studentId);
        if (selected != null && !selected.isStudent()) {
            selected = null;
            studentId = null;
        }
        List<Course> courses = studentId == null ? List.of() : app().courses().listOf(studentId);
        Map<Integer, List<Course>> byDay = new LinkedHashMap<>();
        for (int day = 1; day <= 7; day++) {
            byDay.put(day, new ArrayList<>());
        }
        for (Course course : courses) {
            byDay.computeIfAbsent(course.getDayOfWeek(), key -> new ArrayList<>()).add(course);
        }
        req.setAttribute("students", students);
        req.setAttribute("selectedStudent", selected);
        req.setAttribute("selectedStudentId", studentId);
        req.setAttribute("courses", courses);
        req.setAttribute("coursesByDay", byDay);
        req.setAttribute("templates", app().courses().templates());
        render(req, resp, "teacher/courses");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, Long id)
            throws ServletException, IOException {
        List<User> students = app().users().students();
        Course course = null;
        Long studentId = WebUtils.longParam(req, "studentId");
        if (id != null) {
            course = app().courses().find(id);
            if (course == null) {
                flash(req, "error", "课程不存在");
                redirect(req, resp, "/teacher/courses");
                return;
            }
            studentId = course.getStudentId();
        }
        if (studentId == null && !students.isEmpty()) {
            studentId = students.get(0).getId();
        }
        User selected = studentId == null ? null : app().users().findById(studentId);
        req.setAttribute("students", students);
        req.setAttribute("selectedStudentId", studentId);
        req.setAttribute("selectedStudent", selected);
        req.setAttribute("course", course);
        render(req, resp, "teacher/course-form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "/save" -> {
                    Long id = WebUtils.longParam(req, "id");
                    long studentId = WebUtils.requiredLong(req, "studentId", "学生");
                    requireStudent(studentId);
                    app().courses().save(studentId, id, WebUtils.param(req, "name"),
                            WebUtils.param(req, "teacher"), WebUtils.param(req, "location"),
                            WebUtils.intParam(req, "dayOfWeek", 0),
                            WebUtils.intParam(req, "startSection", 0),
                            WebUtils.intParam(req, "endSection", 0),
                            WebUtils.param(req, "weeks"), WebUtils.param(req, "color", "#5b7cfa"));
                    flash(req, "success", id == null ? "课程已添加" : "课程已更新");
                    redirect(req, resp, "/teacher/courses?studentId=" + studentId);
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "课程");
                    Course course = app().courses().find(id);
                    long studentId = course == null ? 0 : course.getStudentId();
                    app().courses().deleteAsTeacher(id);
                    flash(req, "success", "课程已删除");
                    redirect(req, resp, "/teacher/courses" + (studentId > 0 ? "?studentId=" + studentId : ""));
                }
                case "/apply-template" -> {
                    long studentId = WebUtils.requiredLong(req, "studentId", "学生");
                    long templateId = WebUtils.requiredLong(req, "templateId", "课程模板");
                    requireStudent(studentId);
                    app().courses().applyTemplate(templateId, studentId);
                    flash(req, "success", "模板课程已加入该学生课表");
                    redirect(req, resp, "/teacher/courses?studentId=" + studentId);
                }
                default -> notFound(req, resp, "教师课程操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            String studentId = WebUtils.param(req, "studentId");
            if ("/save".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/teacher/courses/edit?id=" + id);
            } else if ("/save".equals(path) && !studentId.isEmpty()) {
                redirect(req, resp, "/teacher/courses/new?studentId=" + studentId);
            } else {
                redirect(req, resp, "/teacher/courses");
            }
        }
    }

    private void requireStudent(long studentId) {
        User student = app().users().findById(studentId);
        if (student == null || !student.isStudent() || !student.isActive()) {
            throw new BusinessException("所选学生不存在或已停用");
        }
    }
}
