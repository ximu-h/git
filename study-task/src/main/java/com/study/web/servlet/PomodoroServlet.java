package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.entity.PomodoroSession;
import com.study.entity.StudyTask;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 番茄专注：开始、提前完成、取消，并统计累计专注时长。
 */
@WebServlet(name = "pomodoroServlet", urlPatterns = "/pomodoro/*")
public class PomodoroServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        show(req, resp, user);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        PomodoroSession current = app().pomodoro().current(user.getId());
        List<StudyTask> tasks = app().tasks()
                .page(user.getId(), "", null, null, null, 1, 50).getList()
                .stream().filter(task -> task.isEditable() || "DOING".equals(task.getStatus())).toList();
        req.setAttribute("current", current);
        req.setAttribute("tasks", tasks);
        req.setAttribute("recent", app().pomodoro().recent(user.getId(), 12));
        req.setAttribute("totalMinutes", app().pomodoro().totalMinutes(user.getId()));
        req.setAttribute("todayMinutes", app().pomodoro().todayMinutes(user.getId()));
        req.setAttribute("completedCount", app().pomodoro().completedCount(user.getId()));
        render(req, resp, "pomodoro");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "/start" -> {
                    Long taskId = WebUtils.longParam(req, "taskId");
                    int duration = WebUtils.intParam(req, "durationMin", 25);
                    app().pomodoro().start(user.getId(), taskId, duration);
                    flash(req, "success", "专注已开始，保持节奏！");
                }
                case "/finish" -> {
                    long id = WebUtils.requiredLong(req, "id", "专注记录");
                    app().pomodoro().finish(user.getId(), id);
                    flash(req, "success", "本次专注已完成，时长已计入统计");
                }
                case "/cancel" -> {
                    long id = WebUtils.requiredLong(req, "id", "专注记录");
                    app().pomodoro().cancel(user.getId(), id);
                    flash(req, "success", "已取消本次专注");
                }
                default -> {
                    notFound(req, resp, "专注操作不存在：" + path);
                    return;
                }
            }
            redirect(req, resp, "/pomodoro");
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/pomodoro");
        }
    }
}
