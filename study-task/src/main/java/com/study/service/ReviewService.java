package com.study.service;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.Tx;
import com.study.dao.ReviewDao;
import com.study.dao.TaskDao;
import com.study.dao.UserDao;
import com.study.entity.StudyTask;
import com.study.entity.TaskReview;
import com.study.entity.User;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 任务审核业务。审核动作在事务内先对任务行加锁，再校验状态、更新任务并写入审核流水，
 * 保证同一条任务不会被重复通过或重复驳回。
 */
public class ReviewService {

    private final DataSource dataSource;
    private final TaskDao taskDao;
    private final ReviewDao reviewDao;
    private final UserDao userDao;

    public ReviewService(DataSource dataSource, TaskDao taskDao, ReviewDao reviewDao, UserDao userDao) {
        this.dataSource = dataSource;
        this.taskDao = taskDao;
        this.reviewDao = reviewDao;
        this.userDao = userDao;
    }

    public PageResult<StudyTask> page(String keyword, String status, int page, int size) {
        int safePage = Math.max(page, 1);
        String safeStatus = isReviewStatus(status) ? status : null;
        long total = taskDao.countReviewPage(keyword, safeStatus);
        List<StudyTask> list = taskDao.findReviewPage(keyword, safeStatus, (safePage - 1) * size, size);
        return PageResult.of(list, total, safePage, size);
    }

    public List<StudyTask> pendingQueue(int limit) {
        return taskDao.findPendingQueue(limit);
    }

    public StudyTask findForReview(long taskId) {
        StudyTask task = taskDao.findById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在", 404);
        }
        return task;
    }

    public List<TaskReview> history(long taskId) {
        return reviewDao.findByTask(taskId);
    }

    public void approve(long taskId, User reviewer, String comment) {
        review(taskId, reviewer, "APPROVE", normalizeComment(comment, "审核通过，任务完成"));
    }

    public void reject(long taskId, User reviewer, String comment) {
        String value = normalizeComment(comment, "");
        if (value.length() < 2) {
            throw new BusinessException("驳回时必须填写至少 2 个字的审核意见");
        }
        review(taskId, reviewer, "REJECT", value);
    }

    private void review(long taskId, User reviewer, String action, String comment) {
        if (reviewer == null) {
            throw new BusinessException("请先登录", 401);
        }
        Tx.run(dataSource, connection -> {
            StudyTask task = taskDao.findByIdForUpdate(connection, taskId);
            if (task == null) {
                throw new BusinessException("任务不存在", 404);
            }
            if (!"PENDING".equals(task.getStatus())) {
                throw new BusinessException("该任务当前为「" + task.getStatusLabel() + "」，不在待审核状态");
            }
            LocalDateTime now = LocalDateTime.now();
            int rows = "APPROVE".equals(action)
                    ? taskDao.approve(connection, taskId, reviewer.getId(), comment, now)
                    : taskDao.reject(connection, taskId, reviewer.getId(), comment, now);
            if (rows == 0) {
                throw new BusinessException("任务状态已被其他审核人处理，请刷新后再试");
            }
            TaskReview review = new TaskReview();
            review.setTaskId(taskId);
            review.setStudentId(task.getStudentId());
            review.setReviewerId(reviewer.getId());
            review.setAction(action);
            review.setFromStatus("PENDING");
            review.setToStatus("APPROVE".equals(action) ? "APPROVED" : "REJECTED");
            review.setComment(comment);
            reviewDao.insert(connection, review);
            return null;
        });
    }

    /** 教师工作台数据。 */
    public Map<String, Object> workspace(long reviewerId) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("queue", taskDao.findPendingQueue(8));
        model.put("pendingCount", taskDao.countPending());
        model.put("reviewedByMe", reviewDao.countByReviewer(reviewerId));
        model.put("todayReviewed", reviewDao.countTodayByReviewer(reviewerId));
        model.put("recent", reviewDao.findRecentByReviewer(reviewerId, 8));
        model.put("approvedTotal", reviewDao.countByAction("APPROVE"));
        model.put("rejectedTotal", reviewDao.countByAction("REJECT"));
        return model;
    }

    public List<User> activeStudents() {
        return userDao.findActiveStudents();
    }

    private String normalizeComment(String comment, String fallback) {
        String value = comment == null ? "" : comment.trim();
        if (value.isEmpty()) {
            return fallback;
        }
        return value.length() > 500 ? value.substring(0, 500) : value;
    }

    private boolean isReviewStatus(String status) {
        return "PENDING".equals(status) || "APPROVED".equals(status) || "REJECTED".equals(status);
    }
}
