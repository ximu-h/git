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
import java.util.Map;

/**
 * 教师审核工作台：待审核队列、审核列表、任务详情以及通过/驳回操作。
 */
@WebServlet(name = "reviewServlet", urlPatterns = "/review/*")
public class ReviewServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        switch (path) {
            case "", "/" -> dashboard(req, resp, user);
            case "/list" -> list(req, resp);
            case "/detail" -> detail(req, resp);
            default -> notFound(req, resp, "审核页面不存在：" + path);
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Map<String, Object> workspace = app().reviews().workspace(user.getId());
        req.setAttribute("workspace", workspace);
        req.setAttribute("students", app().reviews().activeStudents());
        render(req, resp, "review");
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        String status = WebUtils.param(req, "status");
        PageResult<StudyTask> page = app().reviews().page(keyword, status, page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        render(req, resp, "review-list");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            long id = WebUtils.requiredLong(req, "id", "任务");
            StudyTask task = app().reviews().findForReview(id);
            TaskService.TaskDetail detail = app().tasks().detailForReview(id);
            req.setAttribute("task", task);
            req.setAttribute("tags", detail.tags());
            req.setAttribute("reviews", detail.reviews());
            req.setAttribute("canReview", "PENDING".equals(task.getStatus()));
            render(req, resp, "review-detail");
        } catch (BusinessException e) {
            notFound(req, resp, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        User reviewer = currentUser(req);
        try {
            long id = WebUtils.requiredLong(req, "id", "任务");
            switch (path) {
                case "/approve" -> {
                    app().reviews().approve(id, reviewer, WebUtils.param(req, "comment"));
                    flash(req, "success", "已审核通过，任务状态更新为已完成");
                }
                case "/reject" -> {
                    app().reviews().reject(id, reviewer, WebUtils.param(req, "comment"));
                    flash(req, "success", "已驳回，学生可修改后重新提交");
                }
                default -> {
                    notFound(req, resp, "审核操作不存在：" + path);
                    return;
                }
            }
            redirect(req, resp, "/review/detail?id=" + id);
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String back = WebUtils.param(req, "id");
            redirect(req, resp, back.isEmpty() ? "/review" : "/review/detail?id=" + back);
        }
    }
}
