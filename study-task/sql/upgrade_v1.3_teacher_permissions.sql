-- =============================================================
-- v1.3 升级脚本：教师发布任务 / 课程表维护 / 公告发布
-- 适用于已经执行过旧版 schema.sql 的 study_task 数据库。
-- 执行一次即可；重复执行 ADD COLUMN 会报字段已存在。
-- =============================================================
USE study_task;

ALTER TABLE study_task
    ADD COLUMN publisher_id BIGINT NULL COMMENT '发布人：学生自建或教师发布' AFTER student_id,
    ADD COLUMN origin VARCHAR(16) NOT NULL DEFAULT 'STUDENT' COMMENT '任务来源：STUDENT/TEACHER' AFTER publisher_id,
    ADD KEY idx_task_publisher (publisher_id, origin),
    ADD CONSTRAINT fk_task_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id) ON DELETE SET NULL;

-- 历史任务全部视为学生自建，发布人回填为学生本人
UPDATE study_task SET publisher_id = student_id WHERE publisher_id IS NULL;

-- 新权限
INSERT INTO sys_permission (id, code, name, module) VALUES
    (13, 'task:publish', '教师发布任务', '任务'),
    (14, 'notice:publish', '教师发布公告', '公告'),
    (15, 'course:view', '课程表查看', '课程')
ON DUPLICATE KEY UPDATE code = VALUES(code), name = VALUES(name), module = VALUES(module);

-- 管理员补齐新权限
INSERT IGNORE INTO sys_role_permission (role_id, permission_id) VALUES
    (1, 13), (1, 14), (1, 15);

-- 教师：发布任务/公告、维护课程表、查看课程表
INSERT IGNORE INTO sys_role_permission (role_id, permission_id) VALUES
    (2, 3), (2, 13), (2, 14), (2, 15);

-- 学生：课程表改为只读，移除课程管理，增加查看权限
DELETE FROM sys_role_permission WHERE role_id = 3 AND permission_id = 3;
INSERT IGNORE INTO sys_role_permission (role_id, permission_id) VALUES
    (3, 15);

UPDATE sys_role
   SET description = '发布并删除学习任务和公告，维护学生课程表，审核学生提交'
 WHERE code = 'TEACHER';

UPDATE sys_role
   SET description = '管理个人学习任务、专注记录与统计，课程表只读'
 WHERE code = 'STUDENT';
