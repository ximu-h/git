package com.study.dao;

import com.study.entity.TaskReview;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;

/**
 * 审核记录数据访问。
 */
public class ReviewDao extends DaoSupport {

    public ReviewDao(DataSource dataSource) {
        super(dataSource);
    }

    public long insert(Connection connection, TaskReview review) {
        return insert(connection, """
                INSERT INTO task_review (task_id, student_id, reviewer_id, action,
                                         from_status, to_status, comment)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, review.getTaskId(), review.getStudentId(), review.getReviewerId(),
                review.getAction(), review.getFromStatus(), review.getToStatus(), review.getComment());
    }

    public List<TaskReview> findByTask(long taskId) {
        return queryList("""
                SELECT tr.*, t.title AS task_title, s.real_name AS student_name,
                       r.real_name AS reviewer_name
                FROM task_review tr
                JOIN study_task t ON t.id = tr.task_id
                JOIN sys_user s ON s.id = tr.student_id
                JOIN sys_user r ON r.id = tr.reviewer_id
                WHERE tr.task_id = ?
                ORDER BY tr.create_time DESC, tr.id DESC
                """, TaskReview.class, taskId);
    }

    public List<TaskReview> findRecentByReviewer(long reviewerId, int limit) {
        return queryList("""
                SELECT tr.*, t.title AS task_title, s.real_name AS student_name,
                       r.real_name AS reviewer_name
                FROM task_review tr
                JOIN study_task t ON t.id = tr.task_id
                JOIN sys_user s ON s.id = tr.student_id
                JOIN sys_user r ON r.id = tr.reviewer_id
                WHERE tr.reviewer_id = ?
                ORDER BY tr.create_time DESC, tr.id DESC
                LIMIT ?
                """, TaskReview.class, reviewerId, limit);
    }

    public List<TaskReview> findRecentByStudent(long studentId, int limit) {
        return queryList("""
                SELECT tr.*, t.title AS task_title, s.real_name AS student_name,
                       r.real_name AS reviewer_name
                FROM task_review tr
                JOIN study_task t ON t.id = tr.task_id
                JOIN sys_user s ON s.id = tr.student_id
                JOIN sys_user r ON r.id = tr.reviewer_id
                WHERE tr.student_id = ?
                ORDER BY tr.create_time DESC, tr.id DESC
                LIMIT ?
                """, TaskReview.class, studentId, limit);
    }

    public List<TaskReview> findRecent(int limit) {
        return queryList("""
                SELECT tr.*, t.title AS task_title, s.real_name AS student_name,
                       r.real_name AS reviewer_name
                FROM task_review tr
                JOIN study_task t ON t.id = tr.task_id
                JOIN sys_user s ON s.id = tr.student_id
                JOIN sys_user r ON r.id = tr.reviewer_id
                ORDER BY tr.create_time DESC, tr.id DESC
                LIMIT ?
                """, TaskReview.class, limit);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM task_review");
    }

    public long countByAction(String action) {
        return queryCount("SELECT COUNT(*) FROM task_review WHERE action = ?", action);
    }

    public long countByReviewer(long reviewerId) {
        return queryCount("SELECT COUNT(*) FROM task_review WHERE reviewer_id = ?", reviewerId);
    }

    public long countByTask(long taskId) {
        return queryCount("SELECT COUNT(*) FROM task_review WHERE task_id = ?", taskId);
    }

    public long countToday() {
        return queryCount("SELECT COUNT(*) FROM task_review WHERE DATE(create_time) = CURDATE()");
    }

    public long countTodayByReviewer(long reviewerId) {
        return queryCount("""
                SELECT COUNT(*) FROM task_review
                WHERE reviewer_id = ? AND DATE(create_time) = CURDATE()
                """, reviewerId);
    }
}
