package com.study.dao;

import com.study.entity.PomodoroSession;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 番茄专注记录数据访问。
 */
public class PomodoroDao extends DaoSupport {

    public PomodoroDao(DataSource dataSource) {
        super(dataSource);
    }

    public PomodoroSession findRunning(long userId) {
        return queryOne("""
                SELECT p.*, t.title AS task_title
                FROM pomodoro_session p LEFT JOIN study_task t ON t.id = p.task_id
                WHERE p.user_id = ? AND p.status = 'RUNNING'
                ORDER BY p.id DESC LIMIT 1
                """, PomodoroSession.class, userId);
    }

    public PomodoroSession findById(long id) {
        return queryOne("""
                SELECT p.*, t.title AS task_title
                FROM pomodoro_session p LEFT JOIN study_task t ON t.id = p.task_id
                WHERE p.id = ?
                """, PomodoroSession.class, id);
    }

    public long start(long userId, Long taskId, int durationMin) {
        return insert("""
                INSERT INTO pomodoro_session (user_id, task_id, start_time, end_time, duration_min, status)
                VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL ? MINUTE), ?, 'RUNNING')
                """, userId, taskId, durationMin, durationMin);
    }

    public int finish(Connection connection, long id, long userId, LocalDateTime endTime) {
        return update(connection, """
                UPDATE pomodoro_session
                   SET status = 'COMPLETED',
                       end_time = ?,
                       duration_min = GREATEST(1, LEAST(duration_min, TIMESTAMPDIFF(MINUTE, start_time, ?)))
                 WHERE id = ? AND user_id = ? AND status = 'RUNNING'
                """, endTime, endTime, id, userId);
    }

    public int cancel(long id, long userId) {
        return update("""
                UPDATE pomodoro_session SET status = 'CANCELED', end_time = NOW()
                 WHERE id = ? AND user_id = ? AND status = 'RUNNING'
                """, id, userId);
    }

    public List<PomodoroSession> findRecent(long userId, int limit) {
        return queryList("""
                SELECT p.*, t.title AS task_title
                FROM pomodoro_session p LEFT JOIN study_task t ON t.id = p.task_id
                WHERE p.user_id = ?
                ORDER BY p.id DESC LIMIT ?
                """, PomodoroSession.class, userId, limit);
    }

    public long sumCompletedMinutes(long userId) {
        return queryCount("""
                SELECT COALESCE(SUM(duration_min), 0) FROM pomodoro_session
                WHERE user_id = ? AND status = 'COMPLETED'
                """, userId);
    }

    public long sumTodayMinutes(long userId) {
        return queryCount("""
                SELECT COALESCE(SUM(duration_min), 0) FROM pomodoro_session
                WHERE user_id = ? AND status = 'COMPLETED' AND DATE(start_time) = CURDATE()
                """, userId);
    }

    public long countCompleted(long userId) {
        return queryCount("""
                SELECT COUNT(*) FROM pomodoro_session WHERE user_id = ? AND status = 'COMPLETED'
                """, userId);
    }

    public List<Map<String, Object>> dailyMinutes(long userId, int days) {
        return queryMaps("""
                SELECT DATE(start_time) AS day, COALESCE(SUM(duration_min), 0) AS total
                FROM pomodoro_session
                WHERE user_id = ? AND status = 'COMPLETED'
                  AND start_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                GROUP BY DATE(start_time)
                ORDER BY day
                """, userId, days - 1);
    }
}
