-- =============================================================
-- 学习任务管理系统 1.2 数据库脚本
-- 环境：MySQL 8.0（兼容 5.7 的基础语法）
-- 说明：本脚本会重建业务表，请先备份旧数据后再执行。
--       演示账号由应用首次启动时的 DataInitializer 自动写入。
-- =============================================================

CREATE DATABASE IF NOT EXISTS study_task
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE study_task;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 兼容 1.1 旧版表结构：旧版主表名为 task，先删除避免外键名冲突
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS task_tag;
DROP TABLE IF EXISTS tag;
DROP TABLE IF EXISTS task_review;
DROP TABLE IF EXISTS pomodoro_session;
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS course_template;
DROP TABLE IF EXISTS study_task;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;

SET FOREIGN_KEY_CHECKS = 1;

-- -------------------------------------------------------------
-- 1. 角色与权限（RBAC）
-- -------------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色主键',
    code        VARCHAR(32)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200) NULL COMMENT '角色说明',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

CREATE TABLE sys_permission (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '权限主键',
    code        VARCHAR(64) NOT NULL COMMENT '权限编码，如 task:review',
    name        VARCHAR(64) NOT NULL COMMENT '权限名称',
    module      VARCHAR(32) NOT NULL COMMENT '所属模块',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_perm_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限表';

CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE,
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色权限关联表';

-- -------------------------------------------------------------
-- 2. 用户
-- -------------------------------------------------------------
CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username        VARCHAR(50)  NOT NULL COMMENT '登录名',
    password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码散列',
    real_name       VARCHAR(50)  NOT NULL COMMENT '姓名',
    student_no      VARCHAR(30)  NULL COMMENT '学号/工号',
    email           VARCHAR(100) NULL COMMENT '邮箱',
    phone           VARCHAR(30)  NULL COMMENT '手机号',
    avatar          VARCHAR(255) NULL COMMENT '头像地址或颜色标识',
    role_id         BIGINT       NOT NULL COMMENT '角色',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常，0 停用',
    last_login_time DATETIME     NULL COMMENT '最近登录时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role (role_id),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -------------------------------------------------------------
-- 3. 课程与课程模板
-- -------------------------------------------------------------
CREATE TABLE course (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '课程主键',
    student_id    BIGINT      NOT NULL COMMENT '所属学生',
    name          VARCHAR(80) NOT NULL COMMENT '课程名称',
    teacher       VARCHAR(50) NULL COMMENT '任课教师',
    location      VARCHAR(80) NULL COMMENT '上课地点',
    day_of_week   TINYINT     NOT NULL COMMENT '星期：1-7',
    start_section TINYINT     NOT NULL COMMENT '开始节次：1-12',
    end_section   TINYINT     NOT NULL COMMENT '结束节次：1-12',
    weeks         VARCHAR(40) NULL COMMENT '上课周次，如 1-16周',
    color         VARCHAR(20) NULL COMMENT '课表颜色',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_course_student (student_id),
    CONSTRAINT fk_course_student FOREIGN KEY (student_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生课程表';

CREATE TABLE course_template (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '模板主键',
    name          VARCHAR(80) NOT NULL COMMENT '课程名称',
    teacher       VARCHAR(50) NULL,
    location      VARCHAR(80) NULL,
    day_of_week   TINYINT     NOT NULL,
    start_section TINYINT     NOT NULL,
    end_section   TINYINT     NOT NULL,
    weeks         VARCHAR(40) NULL,
    color         VARCHAR(20) NULL,
    created_by    BIGINT      NULL,
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_template_created (created_by),
    CONSTRAINT fk_template_user FOREIGN KEY (created_by) REFERENCES sys_user (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '公共课程模板';

-- -------------------------------------------------------------
-- 4. 学习任务与审核
-- -------------------------------------------------------------
CREATE TABLE study_task (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务主键',
    student_id          BIGINT       NOT NULL COMMENT '任务所属学生',
    publisher_id        BIGINT       NULL COMMENT '发布人：学生自建或教师发布',
    origin              VARCHAR(16)  NOT NULL DEFAULT 'STUDENT' COMMENT '任务来源：STUDENT/TEACHER',
    course_id           BIGINT       NULL COMMENT '关联课程，可为空',
    title               VARCHAR(120) NOT NULL COMMENT '任务标题',
    description         TEXT         NULL COMMENT '任务说明',
    priority            VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM' COMMENT 'HIGH/MEDIUM/LOW',
    status              VARCHAR(16)  NOT NULL DEFAULT 'TODO' COMMENT 'TODO/DOING/PENDING/APPROVED/REJECTED/CANCELED',
    plan_date           DATE         NULL COMMENT '计划完成日期',
    due_time            DATETIME     NULL COMMENT '截止时间',
    estimate_min        INT          NOT NULL DEFAULT 0 COMMENT '预计分钟',
    actual_min          INT          NOT NULL DEFAULT 0 COMMENT '实际专注分钟',
    submit_time         DATETIME     NULL COMMENT '最近提交审核时间',
    finish_time         DATETIME     NULL COMMENT '审核通过时间',
    reviewer_id         BIGINT       NULL COMMENT '最近审核人',
    last_review_time    DATETIME     NULL COMMENT '最近审核时间',
    last_review_comment VARCHAR(500) NULL COMMENT '最近审核意见',
    deleted             TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除标记',
    create_time         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_task_student (student_id, status),
    KEY idx_task_publisher (publisher_id, origin),
    KEY idx_task_status (status),
    KEY idx_task_course (course_id),
    KEY idx_task_reviewer (reviewer_id),
    CONSTRAINT fk_task_student FOREIGN KEY (student_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_task_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT fk_task_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE SET NULL,
    CONSTRAINT fk_task_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学习任务表';

CREATE TABLE task_review (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '审核记录主键',
    task_id     BIGINT       NOT NULL COMMENT '被审核任务',
    student_id  BIGINT       NOT NULL COMMENT '任务所属学生（冗余，便于查询）',
    reviewer_id BIGINT       NOT NULL COMMENT '审核人',
    action      VARCHAR(16)  NOT NULL COMMENT 'APPROVE/REJECT',
    from_status VARCHAR(16)  NOT NULL COMMENT '审核前状态',
    to_status   VARCHAR(16)  NOT NULL COMMENT '审核后状态',
    comment     VARCHAR(500) NULL COMMENT '审核意见',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_review_task (task_id),
    KEY idx_review_reviewer (reviewer_id),
    KEY idx_review_student (student_id),
    CONSTRAINT fk_review_task FOREIGN KEY (task_id) REFERENCES study_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_student FOREIGN KEY (student_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务审核记录表';

-- -------------------------------------------------------------
-- 5. 标签、专注记录、公告、操作日志
-- -------------------------------------------------------------
CREATE TABLE tag (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    name        VARCHAR(20) NOT NULL,
    color       VARCHAR(20) NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_user_name (user_id, name),
    CONSTRAINT fk_tag_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务标签';

CREATE TABLE task_tag (
    task_id BIGINT NOT NULL,
    tag_id  BIGINT NOT NULL,
    PRIMARY KEY (task_id, tag_id),
    CONSTRAINT fk_tt_task FOREIGN KEY (task_id) REFERENCES study_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_tt_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务标签关联表';

CREATE TABLE pomodoro_session (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    user_id      BIGINT      NOT NULL,
    task_id      BIGINT      NULL,
    start_time   DATETIME    NOT NULL,
    end_time     DATETIME    NULL,
    duration_min INT         NOT NULL DEFAULT 25,
    status       VARCHAR(16) NOT NULL DEFAULT 'RUNNING' COMMENT 'RUNNING/COMPLETED/CANCELED',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_pomo_user (user_id, start_time),
    KEY idx_pomo_task (task_id),
    CONSTRAINT fk_pomo_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_pomo_task FOREIGN KEY (task_id) REFERENCES study_task (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '番茄专注记录';

CREATE TABLE notice (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    title        VARCHAR(120) NOT NULL,
    content      TEXT         NOT NULL,
    type         VARCHAR(20)  NOT NULL DEFAULT 'SYSTEM' COMMENT 'SYSTEM/COURSE/REVIEW',
    pinned       TINYINT      NOT NULL DEFAULT 0,
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1 发布，0 草稿',
    publisher_id BIGINT       NULL,
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notice_status (status, pinned),
    CONSTRAINT fk_notice_user FOREIGN KEY (publisher_id) REFERENCES sys_user (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统公告';

CREATE TABLE operation_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NULL,
    username     VARCHAR(50)  NULL COMMENT '操作人快照',
    role_code    VARCHAR(32)  NULL COMMENT '角色快照',
    module       VARCHAR(32)  NOT NULL COMMENT '功能模块',
    action       VARCHAR(64)  NOT NULL COMMENT '操作动作',
    method       VARCHAR(8)   NOT NULL COMMENT 'HTTP 方法',
    uri          VARCHAR(255) NOT NULL,
    params       VARCHAR(800) NULL COMMENT '脱敏后的请求参数',
    ip           VARCHAR(64)  NULL,
    status_code  INT          NOT NULL DEFAULT 200,
    success      TINYINT      NOT NULL DEFAULT 1,
    duration_ms  INT          NOT NULL DEFAULT 0,
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_log_time (create_time),
    KEY idx_log_user (user_id),
    KEY idx_log_module (module)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

-- -------------------------------------------------------------
-- 6. 初始化角色、权限
-- -------------------------------------------------------------
INSERT INTO sys_role (id, code, name, description) VALUES
    (1, 'ADMIN', '系统管理员', '管理用户、角色权限、公告、课程模板与操作日志'),
    (2, 'TEACHER', '教师', '发布并删除学习任务和公告，维护学生课程表，审核学生提交'),
    (3, 'STUDENT', '学生', '管理个人学习任务、专注记录与统计，课程表只读');

INSERT INTO sys_permission (id, code, name, module) VALUES
    (1, 'task:manage', '学习任务管理', '任务'),
    (2, 'task:review', '任务审核', '审核'),
    (3, 'course:manage', '课程表管理', '课程'),
    (4, 'pomodoro:use', '专注计时', '专注'),
    (5, 'stats:view', '统计分析', '统计'),
    (6, 'profile:manage', '个人中心', '个人'),
    (7, 'admin:user', '用户管理', '管理'),
    (8, 'admin:role', '角色权限管理', '管理'),
    (9, 'admin:notice', '公告管理', '管理'),
    (10, 'admin:course', '课程模板管理', '管理'),
    (11, 'admin:log', '操作日志查看', '管理'),
    (12, 'admin:dashboard', '管理看板', '管理'),
    (13, 'task:publish', '教师发布任务', '任务'),
    (14, 'notice:publish', '教师发布公告', '公告'),
    (15, 'course:view', '课程表查看', '课程');

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
    -- 管理员：全部权限
    (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
    (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12),
    (1, 13), (1, 14), (1, 15),
    -- 教师：审核、发布任务/公告、维护课程、统计、个人中心
    (2, 2), (2, 3), (2, 5), (2, 6), (2, 13), (2, 14), (2, 15),
    -- 学生：个人任务、专注、统计、个人中心；课程表只读
    (3, 1), (3, 4), (3, 5), (3, 6), (3, 15);

-- 完成
SELECT '数据库 study_task 初始化完成' AS message;
