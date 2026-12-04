package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.StudyTask;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 教师任务发布：面向指定学生发布任务，查看并删除自己发布的任务。
 */
@WebServlet(name = "teacherTaskServlet", urlPatterns = "/teacher/tasks/*")
public class TeacherTaskServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "", "/" -> list(req, resp, user);
                case "/new" -> form(req, resp);
                case "/edit" -> editForm(req, resp, user);
                default -> notFound(req, resp, "教师任务页面不存在：" + path);
            }
        } catch (BusinessException e) {
            if (e.getCode() == 404) {
                notFound(req, resp, e.getMessage());
            } else {
                flash(req, "error", e.getMessage());
                redirect(req, resp, "/teacher/tasks");
            }
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        String status = WebUtils.param(req, "status");
        Long studentId = WebUtils.longParam(req, "studentId");
        PageResult<StudyTask> page = app().tasks().publishedPage(user.getId(), keyword, studentId,
                status, page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        req.setAttribute("studentId", studentId);
        req.setAttribute("students", app().users().students());
        render(req, resp, "teacher/tasks");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long studentId = WebUtils.longParam(req, "studentId");
        req.setAttribute("editing", false);
        req.setAttribute("students", app().users().students());
        req.setAttribute("selectedStudentId", studentId);
        req.setAttribute("courses", studentId == null ? List.of() : app().tasks().courses(studentId));
        render(req, resp, "teacher/task-form");
    }

    private void editForm(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        long id = WebUtils.requiredLong(req, "id", "任务");
        StudyTask task = app().tasks().findPublished(id, user.getId());
        req.setAttribute("editing", true);
        req.setAttribute("task", task);
        req.setAttribute("selectedStudentId", task.getStudentId());
        req.setAttribute("courses", app().tasks().courses(task.getStudentId()));
        render(req, resp, "teacher/task-form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "" -> {
                    long studentId = WebUtils.requiredLong(req, "studentId", "学生");
                    requireActiveStudent(studentId);
                    app().tasks().publish(user.getId(), studentId, WebUtils.param(req, "title"),
                            WebUtils.param(req, "description"), WebUtils.param(req, "priority", "MEDIUM"),
                            courseId(req), WebUtils.dateParam(req, "planDate"),
                            WebUtils.dateTimeParam(req, "dueTime"), estimate(req));
                    flash(req, "success", "任务已发布给该学生");
                    redirect(req, resp, "/teacher/tasks");
                }
                case "/edit" -> {
                    long id = WebUtils.requiredLong(req, "id", "任务");
                    app().tasks().updatePublished(id, user.getId(), WebUtils.param(req, "title"),
                            WebUtils.param(req, "description"), WebUtils.param(req, "priority", "MEDIUM"),
                            courseId(req), WebUtils.dateParam(req, "planDate"),
                            WebUtils.dateTimeParam(req, "dueTime"), estimate(req));
                    flash(req, "success", "任务内容已更新，学生端会看到最新要求");
                    redirect(req, resp, "/teacher/tasks");
                }
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "任务");
                    app().tasks().deletePublished(id, user.getId());
                    flash(req, "success", "已删除你发布的任务");
                    redirect(req, resp, "/teacher/tasks");
                }
                default -> notFound(req, resp, "教师任务操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            if ("/edit".equals(path)) {
                String id = WebUtils.param(req, "id");
                redirect(req, resp, id.isEmpty() ? "/teacher/tasks" : "/teacher/tasks/edit?id=" + id);
            } else {
                String studentId = WebUtils.param(req, "studentId");
                if ("".equals(path) && !studentId.isEmpty()) {
                    redirect(req, resp, "/teacher/tasks/new?studentId=" + studentId);
                } else {
                    redirect(req, resp, "/teacher/tasks");
                }
            }
        }
    }

    private void requireActiveStudent(long studentId) {
        User student = app().users().findById(studentId);
        if (student == null || !student.isStudent() || !student.isActive()) {
            throw new BusinessException("所选学生不存在或已停用");
        }
    }

    private Long courseId(HttpServletRequest req) {
        Long value = WebUtils.longParam(req, "courseId");
        return value == null || value <= 0 ? null : value;
    }

    private Integer estimate(HttpServletRequest req) {
        String raw = WebUtils.param(req, "estimateMin");
        if (raw.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new BusinessException("预计时长需为整数分钟");
        }
    }
}
