package com.study.web.servlet;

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
 * 学生课程表：只读周视图。课程由教师统一维护，学生不能新增、编辑或删除。
 */
@WebServlet(name = "courseServlet", urlPatterns = "/courses/*")
public class CourseServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        if ("".equals(path) || "/".equals(path)) {
            list(req, resp, user);
            return;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "课程表由教师维护，学生只能查看");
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

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "课程表由教师维护，学生不能修改");
    }
}
