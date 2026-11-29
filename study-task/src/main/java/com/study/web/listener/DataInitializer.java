package com.study.web.listener;

import com.study.common.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 演示数据初始化：仅在 sys_user 为空时执行，账号密码使用 BCrypt 散列。
 * 包含四个账号、两套课程表、覆盖全部状态的学习任务、审核记录、专注记录与公告。
 */
public final class DataInitializer {

    private DataInitializer() {
    }

    public static void seed(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                new DataInitializer.Seed(connection).run();
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static final class Seed {

        private final Connection connection;
        private final Map<String, Long> users = new LinkedHashMap<>();
        private final Map<String, Long> courses = new LinkedHashMap<>();
        private final Map<String, Long> tags = new LinkedHashMap<>();
        private final Map<String, Long> tasks = new LinkedHashMap<>();

        private Seed(Connection connection) {
            this.connection = connection;
        }

        private void run() throws SQLException {
            long admin = insertUser("admin", "admin123", "系统管理员", null, "admin@study.local", 1, 1);
            long teacher1 = insertUser("teacher01", "123456", "王建国", "T2001", "wang@study.local", 2, 1);
            long teacher2 = insertUser("teacher02", "123456", "赵敏", "T2002", "zhao@study.local", 2, 1);
            long student1 = insertUser("student01", "123456", "李明", "20230101", "liming@study.local", 3, 1);
            long student2 = insertUser("student02", "123456", "王小雨", "20230102", "wangxy@study.local", 3, 1);
            users.put("admin", admin);
            users.put("teacher1", teacher1);
            users.put("teacher2", teacher2);
            users.put("student1", student1);
            users.put("student2", student2);

            long javaWeb = insertCourse(student1, "JavaWeb 应用开发", "王建国", "实验楼 A305", 1, 1, 2, "1-16周", "#5b7cfa");
            long database = insertCourse(student1, "数据库原理", "赵敏", "教学楼 B201", 3, 3, 4, "1-16周", "#16a37b");
            long software = insertCourse(student1, "软件工程", "王建国", "教学楼 C102", 5, 5, 6, "1-12周", "#f08a3c");
            long javaWeb2 = insertCourse(student2, "JavaWeb 应用开发", "王建国", "实验楼 A305", 1, 1, 2, "1-16周", "#5b7cfa");
            insertCourse(student2, "数据结构", "赵敏", "教学楼 B302", 2, 3, 4, "1-16周", "#8b5cf6");
            courses.put("javaWeb", javaWeb);
            courses.put("database", database);
            courses.put("software", software);
            courses.put("javaWeb2", javaWeb2);

            long tagDesign = insertTag(student1, "课程设计", "#5b7cfa");
            long tagLab = insertTag(student1, "实验", "#16a37b");
            long tagReview = insertTag(student1, "复习", "#f08a3c");
            tags.put("design", tagDesign);
            tags.put("lab", tagLab);
            tags.put("review", tagReview);
            long tag2 = insertTag(student2, "实验", "#16a37b");
            tags.put("lab2", tag2);

            LocalDateTime now = LocalDateTime.now();
            long tLogin = insertTask(student1, javaWeb, "完成课程设计登录与权限模块", "实现登录、注销、RBAC 权限过滤与操作日志，使用 Filter 统一拦截。",
                    "HIGH", "DOING", now.toLocalDate(), now.plusDays(2), 240, 45, null, null, null, null, null);
            long tFilter = insertTask(student1, javaWeb, "整理 Filter 与 Listener 实验报告", "对比编码过滤器、权限过滤器与会话监听器的执行顺序，附运行截图。",
                    "MEDIUM", "TODO", now.toLocalDate().plusDays(1), now.plusDays(5), 120, 0, null, null, null, null, null);
            long tReview = insertTask(student1, javaWeb, "实现任务审核流程", "学生提交审核后进入待审核队列，教师可通过或驳回并填写意见，审核记录可追溯。",
                    "HIGH", "PENDING", now.toLocalDate(), now.plusDays(1), 180, 110, now.minusHours(2), null, null, null, null);
            long tDb = insertTask(student1, database, "搭建 MySQL 数据库与初始脚本", "完成 10 张表的 DDL、外键与索引设计，编写演示数据脚本并验证。",
                    "HIGH", "APPROVED", now.toLocalDate().minusDays(2), now.minusDays(2), 180, 95,
                    now.minusDays(2), now.minusDays(1), teacher1, "建表规范，索引设计合理，审核通过。",
                    now.minusDays(1));
            long tDoc = insertTask(student1, software, "编写需求分析文档", "包含用例图、业务流程图与任务状态流转说明。",
                    "MEDIUM", "REJECTED", now.toLocalDate().minusDays(3), now.minusDays(3), 150, 60,
                    now.minusDays(3), null, teacher1,
                    "缺少用例图和状态流转说明，请补充后重新提交。", now.minusDays(3).plusHours(2));
            long tOld = insertTask(student1, software, "旧方案技术调研", "调研 Spring Boot 方案与本课程 JavaWeb 要求的差异。",
                    "LOW", "CANCELED", now.toLocalDate().minusDays(7), now.minusDays(6), 60, 0, null, null, null, null, null);
            long tLogin2 = insertTask(student2, javaWeb2, "完成 Servlet 登录校验", "使用 HttpSession 保存登录状态，并对未登录请求统一跳转。",
                    "HIGH", "DOING", now.toLocalDate(), now.plusDays(2), 150, 30, null, null, null, null, null);
            long tNormal = insertTask(student2, courses.get("javaWeb2"), "数据库范式练习题", "完成 1NF 到 3NF 的六道练习题并整理错题。",
                    "MEDIUM", "PENDING", now.toLocalDate(), now.plusDays(1), 90, 45, now.minusHours(1), null, null, null, null);
            long tSchedule = insertTask(student2, courses.get("javaWeb2"), "课程表页面开发", "使用 JSP + JSTL 渲染周课表，处理课程时间冲突提示。",
                    "MEDIUM", "APPROVED", now.toLocalDate().minusDays(3), now.minusDays(3), 200, 130,
                    now.minusDays(3), now.minusDays(2), teacher2, "页面结构清晰，冲突校验有效。",
                    now.minusDays(2));
            tasks.put("login", tLogin);
            tasks.put("filter", tFilter);
            tasks.put("review", tReview);
            tasks.put("db", tDb);
            tasks.put("doc", tDoc);
            tasks.put("old", tOld);
            tasks.put("login2", tLogin2);
            tasks.put("normal", tNormal);
            tasks.put("schedule", tSchedule);

            linkTag(tLogin, tagDesign);
            linkTag(tLogin, tagLab);
            linkTag(tFilter, tagLab);
            linkTag(tReview, tagDesign);
            linkTag(tDb, tagDesign);
            linkTag(tDoc, tagReview);
            linkTag(tLogin2, tag2);
            linkTag(tNormal, tag2);

            insertReview(tDb, student1, teacher1, "APPROVE", "PENDING", "APPROVED",
                    "建表规范，索引设计合理，审核通过。", now.minusDays(1));
            insertReview(tDoc, student1, teacher1, "REJECT", "PENDING", "REJECTED",
                    "缺少用例图和状态流转说明，请补充后重新提交。", now.minusDays(3).plusHours(2));
            insertReview(tSchedule, student2, teacher2, "APPROVE", "PENDING", "APPROVED",
                    "页面结构清晰，冲突校验有效。", now.minusDays(2));

            insertPomodoro(student1, tDb, now.minusDays(1).withHour(9).withMinute(0), 95, "COMPLETED");
            insertPomodoro(student1, tLogin, now.withHour(10).withMinute(0), 25, "COMPLETED");
            insertPomodoro(student1, tReview, now.withHour(14).withMinute(30), 25, "COMPLETED");
            insertPomodoro(student2, tSchedule, now.minusDays(2).withHour(15).withMinute(0), 50, "COMPLETED");

            insertNotice("关于课程设计中期检查的通知",
                    "本周五下午 14:00 在实验楼 A305 进行课程设计中期检查，请各小组准备好数据库脚本、源码与演示环境。",
                    "SYSTEM", 1, 1, admin);
            insertNotice("任务审核标准说明",
                    "提交审核前请确认：任务说明完整、有明确的完成标准、关联了正确课程。教师一般在 24 小时内完成审核。",
                    "REVIEW", 1, 1, teacher1);
            insertNotice("JavaWeb 实验课调整",
                    "因实验室设备维护，本周 JavaWeb 实验课调整到周四第 5-6 节，地点不变。",
                    "COURSE", 0, 1, teacher1);

            insertTemplate("JavaWeb 应用开发", "王建国", "实验楼 A305", 1, 1, 2, "1-16周", "#5b7cfa", admin);
            insertTemplate("数据库原理", "赵敏", "教学楼 B201", 3, 3, 4, "1-16周", "#16a37b", admin);
            insertTemplate("软件工程", "王建国", "教学楼 C102", 5, 5, 6, "1-12周", "#f08a3c", admin);

            insertLog(admin, "admin", "ADMIN", "系统", "初始化演示数据", "SYSTEM", "/init",
                    "demo users=5, tasks=9", "127.0.0.1", 200, 1, 12);
        }

        private long insertUser(String username, String rawPassword, String realName, String studentNo,
                                String email, long roleId, int status) throws SQLException {
            String sql = """
                    INSERT INTO sys_user (username, password, real_name, student_no, email, role_id, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            return insert(sql, username, PasswordUtil.hash(rawPassword), realName, studentNo, email, roleId, status);
        }

        private long insertCourse(long studentId, String name, String teacher, String location, int day,
                                  int start, int end, String weeks, String color) throws SQLException {
            return insert("""
                    INSERT INTO course (student_id, name, teacher, location, day_of_week,
                                        start_section, end_section, weeks, color)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, studentId, name, teacher, location, day, start, end, weeks, color);
        }

        private long insertTag(long userId, String name, String color) throws SQLException {
            return insert("INSERT INTO tag (user_id, name, color) VALUES (?, ?, ?)", userId, name, color);
        }

        private void linkTag(long taskId, long tagId) throws SQLException {
            insert("INSERT INTO task_tag (task_id, tag_id) VALUES (?, ?)", taskId, tagId);
        }

        private long insertTask(long studentId, Long courseId, String title, String description, String priority,
                                String status, java.time.LocalDate planDate, LocalDateTime dueTime,
                                int estimateMin, int actualMin, LocalDateTime submitTime,
                                LocalDateTime finishTime, Long reviewerId, String reviewComment,
                                LocalDateTime reviewTime) throws SQLException {
            return insert("""
                    INSERT INTO study_task (student_id, publisher_id, origin, course_id, title, description,
                                            priority, status, plan_date, due_time, estimate_min, actual_min, submit_time,
                                            finish_time, reviewer_id, last_review_comment, last_review_time)
                    VALUES (?, ?, 'STUDENT', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, studentId, studentId, courseId, title, description, priority, status, planDate,
                    dueTime, estimateMin, actualMin, submitTime, finishTime, reviewerId,
                    reviewComment, reviewTime);
        }

        private void insertReview(long taskId, long studentId, long reviewerId, String action,
                                  String fromStatus, String toStatus, String comment, LocalDateTime time)
                throws SQLException {
            insert("""
                    INSERT INTO task_review (task_id, student_id, reviewer_id, action,
                                             from_status, to_status, comment, create_time)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, taskId, studentId, reviewerId, action, fromStatus, toStatus, comment, time);
        }

        private void insertPomodoro(long userId, Long taskId, LocalDateTime start, int minutes, String status)
                throws SQLException {
            insert("""
                    INSERT INTO pomodoro_session (user_id, task_id, start_time, end_time, duration_min, status)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, userId, taskId, start, start.plusMinutes(minutes), minutes, status);
        }

        private void insertNotice(String title, String content, String type, int pinned, int status, long publisher)
                throws SQLException {
            insert("""
                    INSERT INTO notice (title, content, type, pinned, status, publisher_id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, title, content, type, pinned, status, publisher);
        }

        private void insertTemplate(String name, String teacher, String location, int day, int start,
                                    int end, String weeks, String color, long createdBy) throws SQLException {
            insert("""
                    INSERT INTO course_template (name, teacher, location, day_of_week, start_section,
                                                 end_section, weeks, color, created_by)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, name, teacher, location, day, start, end, weeks, color, createdBy);
        }

        private void insertLog(long userId, String username, String roleCode, String module, String action,
                               String method, String uri, String params, String ip, int statusCode,
                               int success, int durationMs) throws SQLException {
            insert("""
                    INSERT INTO operation_log (user_id, username, role_code, module, action, method, uri,
                                               params, ip, status_code, success, duration_ms)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, userId, username, roleCode, module, action, method, uri, params, ip,
                    statusCode, success, durationMs);
        }

        private long insert(String sql, Object... params) throws SQLException {
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < params.length; i++) {
                    Object value = params[i];
                    if (value instanceof LocalDateTime time) {
                        statement.setTimestamp(i + 1, Timestamp.valueOf(time));
                    } else if (value instanceof java.time.LocalDate date) {
                        statement.setDate(i + 1, java.sql.Date.valueOf(date));
                    } else {
                        statement.setObject(i + 1, value);
                    }
                }
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    return keys.next() ? keys.getLong(1) : 0L;
                }
            }
        }
    }
}
