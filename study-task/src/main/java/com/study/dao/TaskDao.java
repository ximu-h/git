package com.study.dao;

import com.study.entity.StudyTask;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 * 学习任务数据访问。状态变更全部使用带前置状态条件的 UPDATE，
 * 避免并发下把已审核的任务再次修改（乐观并发控制）。
 */
public class TaskDao extends DaoSupport {

    private static final String BASE_SELECT = """
            SELECT t.id, t.student_id, t.publisher_id, t.origin, t.course_id, t.title, t.description,
                   t.priority, t.status, t.plan_date, t.due_time, t.estimate_min, t.actual_min,
                   t.submit_time, t.finish_time, t.reviewer_id, t.last_review_time,
                   t.last_review_comment, t.deleted, t.create_time, t.update_time,
                   s.real_name AS student_name, s.student_no AS student_no,
                   c.name AS course_name, rv.real_name AS reviewer_name,
                   p.real_name AS publisher_name, pr.code AS publisher_role
            FROM study_task t
            JOIN sys_user s ON s.id = t.student_id
            LEFT JOIN course c ON c.id = t.course_id
            LEFT JOIN sys_user rv ON rv.id = t.reviewer_id
            LEFT JOIN sys_user p ON p.id = t.publisher_id
            LEFT JOIN sys_role pr ON pr.id = p.role_id
            """;

    public TaskDao(DataSource dataSource) {
        super(dataSource);
    }

    public StudyTask findById(long id) {
        return queryOne(BASE_SELECT + " WHERE t.id = ? AND t.deleted = 0", StudyTask.class, id);
    }

    public StudyTask findByIdForUpdate(Connection connection, long id) {
        return queryOne(connection, """
                SELECT * FROM study_task WHERE id = ? AND deleted = 0 FOR UPDATE
                """, StudyTask.class, id);
    }

    public List<StudyTask> findPage(long studentId, String keyword, String status, Long courseId,
                                   String priority, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildStudentWhere(studentId, keyword, status, courseId, priority, params);
        params.add(size);
        params.add(offset);
        return queryList(BASE_SELECT + where + """
                 ORDER BY FIELD(t.status, 'DOING', 'PENDING', 'REJECTED', 'TODO', 'APPROVED', 'CANCELED'),
                          t.create_time DESC
                 LIMIT ? OFFSET ?
                """, StudyTask.class, params.toArray());
    }

    public long countPage(long studentId, String keyword, String status, Long courseId, String priority) {
        List<Object> params = new ArrayList<>();
        String where = buildStudentWhere(studentId, keyword, status, courseId, priority, params);
        return queryCount("SELECT COUNT(*) FROM study_task t " + where, params.toArray());
    }

    private String buildStudentWhere(long studentId, String keyword, String status, Long courseId,
                                     String priority, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE t.deleted = 0 AND t.student_id = ?");
        params.add(studentId);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (t.title LIKE ? OR t.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND t.status = ?");
            params.add(status);
        }
        if (courseId != null && courseId > 0) {
            where.append(" AND t.course_id = ?");
            params.add(courseId);
        }
        if (priority != null && !priority.isBlank()) {
            where.append(" AND t.priority = ?");
            params.add(priority);
        }
        return where.toString();
    }

    public List<StudyTask> findByStudentAndStatus(long studentId, String status, int limit) {
        return queryList(BASE_SELECT + """
                 WHERE t.deleted = 0 AND t.student_id = ? AND t.status = ?
                 ORDER BY t.due_time IS NULL, t.due_time, t.create_time DESC
                 LIMIT ?
                """, StudyTask.class, studentId, status, limit);
    }

    /** 教师审核列表：只包含已提交过的任务。 */
    public List<StudyTask> findReviewPage(String keyword, String status, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildReviewWhere(keyword, status, params);
        params.add(size);
        params.add(offset);
        return queryList(BASE_SELECT + where + """
                 ORDER BY CASE t.status WHEN 'PENDING' THEN 0 WHEN 'REJECTED' THEN 1 ELSE 2 END,
                          t.submit_time DESC, t.id DESC
                 LIMIT ? OFFSET ?
                """, StudyTask.class, params.toArray());
    }

    public long countReviewPage(String keyword, String status) {
        List<Object> params = new ArrayList<>();
        String where = buildReviewWhere(keyword, status, params);
        return queryCount("""
                SELECT COUNT(*) FROM study_task t JOIN sys_user s ON s.id = t.student_id
                """ + where, params.toArray());
    }

    private String buildReviewWhere(String keyword, String status, List<Object> params) {
        StringBuilder where = new StringBuilder("""
                 WHERE t.deleted = 0
                   AND t.status IN ('PENDING', 'APPROVED', 'REJECTED')
                """);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (t.title LIKE ? OR s.real_name LIKE ? OR s.student_no LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND t.status = ?");
            params.add(status);
        }
        return where.toString();
    }

    public List<StudyTask> findPendingQueue(int limit) {
        return queryList(BASE_SELECT + """
                 WHERE t.deleted = 0 AND t.status = 'PENDING'
                 ORDER BY t.submit_time ASC, t.id ASC
                 LIMIT ?
                """, StudyTask.class, limit);
    }

    public List<StudyTask> findUpcoming(long studentId, int limit) {
        return queryList(BASE_SELECT + """
                 WHERE t.deleted = 0 AND t.student_id = ?
                   AND t.status IN ('TODO', 'DOING', 'REJECTED')
                   AND t.due_time IS NOT NULL
                 ORDER BY t.due_time ASC
                 LIMIT ?
                """, StudyTask.class, studentId, limit);
    }

    public List<StudyTask> findRecent(long studentId, int limit) {
        return queryList(BASE_SELECT + """
                 WHERE t.deleted = 0 AND t.student_id = ?
                 ORDER BY t.create_time DESC LIMIT ?
                """, StudyTask.class, studentId, limit);
    }

    public long insert(Connection connection, StudyTask task) {
        String sql = """
                INSERT INTO study_task (student_id, publisher_id, origin, course_id, title, description,
                                        priority, status, plan_date, due_time, estimate_min, actual_min, deleted)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0)
                """;
        return insert(connection, sql, task.getStudentId(), task.getPublisherId(), task.getOrigin(),
                task.getCourseId(), task.getTitle(), task.getDescription(), task.getPriority(),
                task.getStatus(), task.getPlanDate(), task.getDueTime(), task.getEstimateMin());
    }

    public long insert(StudyTask task) {
        return insert(null, task);
    }

    public int updateBasic(StudyTask task) {
        String sql = """
                UPDATE study_task
                   SET course_id = ?, title = ?, description = ?, priority = ?,
                       plan_date = ?, due_time = ?, estimate_min = ?
                 WHERE id = ? AND student_id = ? AND deleted = 0
                   AND origin = 'STUDENT'
                   AND status IN ('TODO', 'DOING', 'REJECTED')
                """;
        return update(sql, task.getCourseId(), task.getTitle(), task.getDescription(),
                task.getPriority(), task.getPlanDate(), task.getDueTime(), task.getEstimateMin(),
                task.getId(), task.getStudentId());
    }

    /** 教师修改自己发布的任务；已通过、已取消的任务保持只读。 */
    public int updatePublished(StudyTask task) {
        String sql = """
                UPDATE study_task
                   SET course_id = ?, title = ?, description = ?, priority = ?,
                       plan_date = ?, due_time = ?, estimate_min = ?
                 WHERE id = ? AND publisher_id = ? AND deleted = 0
                   AND origin = 'TEACHER'
                   AND status IN ('TODO', 'DOING', 'PENDING', 'REJECTED')
                """;
        return update(sql, task.getCourseId(), task.getTitle(), task.getDescription(),
                task.getPriority(), task.getPlanDate(), task.getDueTime(), task.getEstimateMin(),
                task.getId(), task.getPublisherId());
    }

    public int start(Connection connection, long id, long studentId) {
        return update(connection, """
                UPDATE study_task SET status = 'DOING'
                 WHERE id = ? AND student_id = ? AND status = 'TODO' AND deleted = 0
                """, id, studentId);
    }

    public int reopen(Connection connection, long id, long studentId) {
        return update(connection, """
                UPDATE study_task SET status = 'DOING'
                 WHERE id = ? AND student_id = ? AND status = 'REJECTED' AND deleted = 0
                """, id, studentId);
    }

    public int submit(Connection connection, long id, long studentId, LocalDateTime submitTime) {
        return update(connection, """
                UPDATE study_task
                   SET status = 'PENDING', submit_time = ?, finish_time = NULL
                 WHERE id = ? AND student_id = ? AND deleted = 0
                   AND status IN ('DOING', 'REJECTED')
                """, submitTime, id, studentId);
    }

    public int withdraw(Connection connection, long id, long studentId) {
        return update(connection, """
                UPDATE study_task SET status = 'DOING'
                 WHERE id = ? AND student_id = ? AND status = 'PENDING' AND deleted = 0
                """, id, studentId);
    }

    public int cancel(Connection connection, long id, long studentId) {
        return update(connection, """
                UPDATE study_task SET status = 'CANCELED'
                 WHERE id = ? AND student_id = ? AND deleted = 0
                   AND status IN ('TODO', 'DOING', 'REJECTED')
                """, id, studentId);
    }

    public int approve(Connection connection, long id, long reviewerId, String comment, LocalDateTime time) {
        return update(connection, """
                UPDATE study_task
                   SET status = 'APPROVED', reviewer_id = ?, last_review_time = ?,
                       last_review_comment = ?, finish_time = ?
                 WHERE id = ? AND status = 'PENDING' AND deleted = 0
                """, reviewerId, time, comment, time, id);
    }

    public int reject(Connection connection, long id, long reviewerId, String comment, LocalDateTime time) {
        return update(connection, """
                UPDATE study_task
                   SET status = 'REJECTED', reviewer_id = ?, last_review_time = ?,
                       last_review_comment = ?, finish_time = NULL
                 WHERE id = ? AND status = 'PENDING' AND deleted = 0
                """, reviewerId, time, comment, id);
    }

    public int softDelete(long id, long studentId) {
        return update("""
                UPDATE study_task SET deleted = 1
                 WHERE id = ? AND student_id = ? AND deleted = 0
                   AND origin = 'STUDENT'
                   AND status IN ('TODO', 'REJECTED', 'CANCELED')
                """, id, studentId);
    }

    /** 教师删除自己发布的任务。 */
    public int softDeleteByPublisher(long id, long publisherId) {
        return update("""
                UPDATE study_task SET deleted = 1
                 WHERE id = ? AND publisher_id = ? AND origin = 'TEACHER' AND deleted = 0
                """, id, publisherId);
    }

    /** 教师发布任务列表。 */
    public List<StudyTask> findPublishedPage(long publisherId, String keyword, Long studentId,
                                             String status, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildPublishedWhere(publisherId, keyword, studentId, status, params);
        params.add(size);
        params.add(offset);
        return queryList(BASE_SELECT + where + """
                 ORDER BY FIELD(t.status, 'PENDING', 'DOING', 'REJECTED', 'TODO', 'APPROVED', 'CANCELED'),
                          t.create_time DESC
                 LIMIT ? OFFSET ?
                """, StudyTask.class, params.toArray());
    }

    public long countPublishedPage(long publisherId, String keyword, Long studentId, String status) {
        List<Object> params = new ArrayList<>();
        String where = buildPublishedWhere(publisherId, keyword, studentId, status, params);
        return queryCount("SELECT COUNT(*) FROM study_task t " + where, params.toArray());
    }

    private String buildPublishedWhere(long publisherId, String keyword, Long studentId,
                                       String status, List<Object> params) {
        StringBuilder where = new StringBuilder("""
                 WHERE t.deleted = 0 AND t.origin = 'TEACHER' AND t.publisher_id = ?
                """);
        params.add(publisherId);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (t.title LIKE ? OR t.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (studentId != null && studentId > 0) {
            where.append(" AND t.student_id = ?");
            params.add(studentId);
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND t.status = ?");
            params.add(status);
        }
        return where.toString();
    }

    public int addActualMinutes(Connection connection, long taskId, int minutes) {
        return update(connection, """
                UPDATE study_task SET actual_min = actual_min + ? WHERE id = ? AND deleted = 0
                """, minutes, taskId);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM study_task WHERE deleted = 0");
    }

    public long countByStatus(String status) {
        return queryCount("SELECT COUNT(*) FROM study_task WHERE deleted = 0 AND status = ?", status);
    }

    public long countByStudent(long studentId) {
        return queryCount("SELECT COUNT(*) FROM study_task WHERE deleted = 0 AND student_id = ?", studentId);
    }

    public long countByStudentAndStatus(long studentId, String status) {
        return queryCount("""
                SELECT COUNT(*) FROM study_task WHERE deleted = 0 AND student_id = ? AND status = ?
                """, studentId, status);
    }

    public long countOverdue(long studentId) {
        return queryCount("""
                SELECT COUNT(*) FROM study_task
                WHERE deleted = 0 AND student_id = ? AND due_time IS NOT NULL
                  AND due_time < NOW() AND status IN ('TODO', 'DOING', 'REJECTED', 'PENDING')
                """, studentId);
    }

    public long countPending() {
        return countByStatus("PENDING");
    }

    public List<StudyTask> findOverdue(long studentId, int limit) {
        return queryList(BASE_SELECT + """
                 WHERE t.deleted = 0 AND t.student_id = ? AND t.due_time IS NOT NULL
                   AND t.due_time < NOW() AND t.status IN ('TODO', 'DOING', 'REJECTED', 'PENDING')
                 ORDER BY t.due_time ASC LIMIT ?
                """, StudyTask.class, studentId, limit);
    }
}
