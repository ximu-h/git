package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.StudyTask;
import com.study.entity.User;
import com.study.service.TaskService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 学生任务模块：看板、列表、详情、表单与状态流转。
 */
@WebServlet(name = "taskServlet", urlPatterns = "/tasks/*")
public class TaskServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "", "/" -> board(req, resp, user);
                case "/list" -> list(req, resp, user);
                case "/detail" -> detail(req, resp, user);
                case "/new" -> form(req, resp, user, null);
                case "/edit" -> form(req, resp, user, WebUtils.requiredLong(req, "id", "任务"));
                default -> notFound(req, resp, "任务页面不存在：" + path);
            }
        } catch (BusinessException e) {
            if (e.getCode() == 404) {
                notFound(req, resp, e.getMessage());
            } else {
                flash(req, "error", e.getMessage());
                redirect(req, resp, "/tasks");
            }
        }
    }

    private void board(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Map<String, Object> board = app().tasks().board(user.getId());
        req.setAttribute("board", board);
        req.setAttribute("courses", app().tasks().courses(user.getId()));
        render(req, resp, "tasks");
    }

    private void list(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        String status = WebUtils.param(req, "status");
        Long courseId = WebUtils.longParam(req, "courseId");
        String priority = WebUtils.param(req, "priority");
        PageResult<StudyTask> page = app().tasks().page(user.getId(), keyword, status, courseId,
                priority, page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        req.setAttribute("courseId", courseId);
        req.setAttribute("priority", priority);
        req.setAttribute("courses", app().tasks().courses(user.getId()));
        render(req, resp, "task-list");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        long id = WebUtils.requiredLong(req, "id", "任务");
        TaskService.TaskDetail detail = app().tasks().detailForStudent(id, user.getId());
        req.setAttribute("task", detail.task());
        req.setAttribute("tags", detail.tags());
        req.setAttribute("reviews", detail.reviews());
        render(req, resp, "task-detail");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, User user, Long id)
            throws ServletException, IOException {
        StudyTask task = null;
        List<Long> selectedTagIds = List.of();
        if (id != null) {
            TaskService.TaskDetail detail = app().tasks().detailForStudent(id, user.getId());
            task = detail.task();
            if (task.isTeacherPublished()) {
                flash(req, "error", "该任务由教师发布，学生不能编辑");
                redirect(req, resp, "/tasks/detail?id=" + id);
                return;
            }
            if (!task.isEditable()) {
                flash(req, "error", "当前状态不允许编辑该任务");
                redirect(req, resp, "/tasks/detail?id=" + id);
                return;
            }
            selectedTagIds = app().tasks().tagIdsOf(id);
        }
        req.setAttribute("task", task);
        req.setAttribute("selectedTagIds", selectedTagIds);
        req.setAttribute("courses", app().tasks().courses(user.getId()));
        req.setAttribute("tags", app().tasks().tags(user.getId()));
        render(req, resp, "task-form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            switch (path) {
                case "" -> {
                    long id = app().tasks().create(user.getId(), title(req), description(req),
                            WebUtils.param(req, "priority", "MEDIUM"), courseId(req),
                            WebUtils.dateParam(req, "planDate"), WebUtils.dateTimeParam(req, "dueTime"),
                            estimate(req), tagIds(req));
                    flash(req, "success", "任务已创建，可开始执行并提交审核");
                    redirect(req, resp, "/tasks/detail?id=" + id);
                }
                case "/edit" -> {
                    long id = WebUtils.requiredLong(req, "id", "任务");
                    app().tasks().update(id, user.getId(), title(req), description(req),
                            WebUtils.param(req, "priority", "MEDIUM"), courseId(req),
                            WebUtils.dateParam(req, "planDate"), WebUtils.dateTimeParam(req, "dueTime"),
                            estimate(req), tagIds(req));
                    flash(req, "success", "任务已更新");
                    redirect(req, resp, "/tasks/detail?id=" + id);
                }
                case "/start" -> transition(req, resp, user, "start", "任务已开始，加油！");
                case "/reopen" -> transition(req, resp, user, "reopen", "任务已重新进入进行中");
                case "/submit" -> transition(req, resp, user, "submit", "已提交审核，请等待教师处理");
                case "/withdraw" -> transition(req, resp, user, "withdraw", "已撤回审核，任务回到进行中");
                case "/cancel" -> transition(req, resp, user, "cancel", "任务已取消");
                case "/delete" -> {
                    long id = WebUtils.requiredLong(req, "id", "任务");
                    app().tasks().delete(id, user.getId());
                    flash(req, "success", "任务已删除");
                    redirect(req, resp, "/tasks/list");
                }
                case "/tags/create" -> {
                    app().tasks().createTag(user.getId(), WebUtils.param(req, "name"),
                            WebUtils.param(req, "color", "#5b7cfa"));
                    flash(req, "success", "标签已创建");
                    redirect(req, resp, returnTo(req, "/tasks/new"));
                }
                case "/tags/delete" -> {
                    long tagId = WebUtils.requiredLong(req, "tagId", "标签");
                    app().tasks().deleteTag(tagId, user.getId());
                    flash(req, "success", "标签已删除");
                    redirect(req, resp, returnTo(req, "/tasks/new"));
                }
                default -> notFound(req, resp, "任务操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String fallback = "/tasks/list";
            if ("/edit".equals(path)) {
                fallback = "/tasks/edit?id=" + WebUtils.param(req, "id");
            } else if ("".equals(path) || path.startsWith("/tags")) {
                fallback = returnTo(req, "/tasks/new");
            } else if (!"/delete".equals(path)) {
                fallback = "/tasks/detail?id=" + WebUtils.param(req, "id");
            }
            redirect(req, resp, fallback);
        }
    }

    private void transition(HttpServletRequest req, HttpServletResponse resp, User user,
                            String action, String message) throws IOException {
        long id = WebUtils.requiredLong(req, "id", "任务");
        switch (action) {
            case "start" -> app().tasks().start(id, user.getId());
            case "reopen" -> app().tasks().reopen(id, user.getId());
            case "submit" -> app().tasks().submit(id, user.getId());
            case "withdraw" -> app().tasks().withdraw(id, user.getId());
            case "cancel" -> app().tasks().cancel(id, user.getId());
            default -> throw new BusinessException("未知操作");
        }
        flash(req, "success", message);
        redirect(req, resp, "/tasks/detail?id=" + id);
    }

    private String returnTo(HttpServletRequest req, String fallback) {
        return WebUtils.safeRedirect(WebUtils.param(req, "returnTo"), fallback);
    }

    private String title(HttpServletRequest req) {
        return WebUtils.param(req, "title");
    }

    private String description(HttpServletRequest req) {
        return WebUtils.param(req, "description");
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

    private List<Long> tagIds(HttpServletRequest req) {
        String[] values = req.getParameterValues("tagIds");
        if (values == null) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>();
        for (String value : values) {
            try {
                ids.add(Long.parseLong(value));
            } catch (NumberFormatException ignored) {
                // 忽略非法标签编号
            }
        }
        return ids;
    }
}
