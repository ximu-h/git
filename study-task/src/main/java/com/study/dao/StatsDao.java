package com.study.dao;

import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 统计查询。返回 Map 行，键名使用 SQL 别名，由 Service 组装成页面模型。
 */
public class StatsDao extends DaoSupport {

    public StatsDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<Map<String, Object>> taskStatusCounts(Long studentId) {
        if (studentId == null) {
            return queryMaps("""
                    SELECT status, COUNT(*) AS total FROM study_task
                    WHERE deleted = 0 GROUP BY status
                    """);
        }
        return queryMaps("""
                SELECT status, COUNT(*) AS total FROM study_task
                WHERE deleted = 0 AND student_id = ? GROUP BY status
                """, studentId);
    }

    /** 近 N 天每天通过审核（完成任务）的数量。 */
    public List<Map<String, Object>> dailyCompleted(Long studentId, int days) {
        String sql = """
                SELECT DATE(finish_time) AS day, COUNT(*) AS total
                FROM study_task
                WHERE deleted = 0 AND status = 'APPROVED' AND finish_time IS NOT NULL
                  AND finish_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                """ + (studentId == null ? "" : " AND student_id = ? ") + """
                GROUP BY DATE(finish_time) ORDER BY day
                """;
        if (studentId == null) {
            return queryMaps(sql, days - 1);
        }
        return queryMaps(sql, days - 1, studentId);
    }

    /** 近 N 天每天提交审核的数量。 */
    public List<Map<String, Object>> dailySubmitted(Long studentId, int days) {
        String sql = """
                SELECT DATE(submit_time) AS day, COUNT(*) AS total
                FROM study_task
                WHERE deleted = 0 AND submit_time IS NOT NULL
                  AND submit_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                """ + (studentId == null ? "" : " AND student_id = ? ") + """
                GROUP BY DATE(submit_time) ORDER BY day
                """;
        if (studentId == null) {
            return queryMaps(sql, days - 1);
        }
        return queryMaps(sql, days - 1, studentId);
    }

    /** 近 N 天每天新增用户。 */
    public List<Map<String, Object>> dailyUsers(int days) {
        return queryMaps("""
                SELECT DATE(create_time) AS day, COUNT(*) AS total
                FROM sys_user
                WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                GROUP BY DATE(create_time) ORDER BY day
                """, days - 1);
    }

    /** 各课程投入的专注分钟数。 */
    public List<Map<String, Object>> courseFocusMinutes(long studentId) {
        return queryMaps("""
                SELECT COALESCE(c.name, '未关联课程') AS name,
                       COALESCE(SUM(p.duration_min), 0) AS total
                FROM pomodoro_session p
                LEFT JOIN study_task t ON t.id = p.task_id
                LEFT JOIN course c ON c.id = t.course_id
                WHERE p.user_id = ? AND p.status = 'COMPLETED'
                GROUP BY c.name ORDER BY total DESC
                """, studentId);
    }

    /** 学生学习排行：通过任务数、专注分钟数。 */
    public List<Map<String, Object>> studentRanking(int limit) {
        return queryMaps("""
                SELECT u.id, u.real_name, u.student_no,
                       COALESCE(t.approved, 0) AS approved,
                       COALESCE(p.minutes, 0) AS minutes
                FROM sys_user u
                JOIN sys_role r ON r.id = u.role_id AND r.code = 'STUDENT'
                LEFT JOIN (
                    SELECT student_id, COUNT(*) AS approved FROM study_task
                    WHERE status = 'APPROVED' AND deleted = 0 GROUP BY student_id
                ) t ON t.student_id = u.id
                LEFT JOIN (
                    SELECT user_id, SUM(duration_min) AS minutes FROM pomodoro_session
                    WHERE status = 'COMPLETED' GROUP BY user_id
                ) p ON p.user_id = u.id
                WHERE u.status = 1
                ORDER BY approved DESC, minutes DESC
                LIMIT ?
                """, limit);
    }

    /** 课程任务统计：任务数、通过数、平均专注分钟。 */
    public List<Map<String, Object>> courseStats() {
        return queryMaps("""
                SELECT c.id, c.name, c.teacher,
                       COUNT(t.id) AS tasks,
                       COALESCE(SUM(t.status = 'APPROVED'), 0) AS approved,
                       COALESCE(AVG(t.actual_min), 0) AS avg_minutes
                FROM course c
                LEFT JOIN study_task t ON t.course_id = c.id AND t.deleted = 0
                GROUP BY c.id, c.name, c.teacher
                ORDER BY tasks DESC, c.id
                LIMIT 10
                """);
    }

    public List<Map<String, Object>> reviewDaily(int days) {
        return queryMaps("""
                SELECT DATE(create_time) AS day, COUNT(*) AS total
                FROM task_review
                WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                GROUP BY DATE(create_time) ORDER BY day
                """, days - 1);
    }

    public List<Map<String, Object>> reviewActionCounts() {
        return queryMaps("""
                SELECT action, COUNT(*) AS total FROM task_review GROUP BY action
                """);
    }

    public long countTodayTasks() {
        return queryCount("SELECT COUNT(*) FROM study_task WHERE DATE(create_time) = CURDATE()");
    }

    public long countTodayReviews() {
        return queryCount("SELECT COUNT(*) FROM task_review WHERE DATE(create_time) = CURDATE()");
    }

    public long countTodayFocusMinutes() {
        return queryCount("""
                SELECT COALESCE(SUM(duration_min), 0) FROM pomodoro_session
                WHERE status = 'COMPLETED' AND DATE(start_time) = CURDATE()
                """);
    }

    public long countActiveUsersToday() {
        return queryCount("SELECT COUNT(*) FROM sys_user WHERE DATE(last_login_time) = CURDATE()");
    }
}
