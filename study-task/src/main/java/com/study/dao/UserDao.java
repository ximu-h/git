package com.study.dao;

import com.study.entity.User;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 * 用户数据访问。所有查询显式列出关联角色字段，便于 JSP 直接展示角色名称。
 */
public class UserDao extends DaoSupport {

    private static final String BASE_SELECT = """
            SELECT u.id, u.username, u.password, u.real_name, u.student_no, u.email, u.phone,
                   u.avatar, u.role_id, u.status, u.last_login_time, u.create_time, u.update_time,
                   r.code AS role_code, r.name AS role_name
            FROM sys_user u
            JOIN sys_role r ON r.id = u.role_id
            """;

    public UserDao(DataSource dataSource) {
        super(dataSource);
    }

    public User findByUsername(String username) {
        return queryOne(BASE_SELECT + " WHERE u.username = ?", User.class, username);
    }

    public User findById(long id) {
        return queryOne(BASE_SELECT + " WHERE u.id = ?", User.class, id);
    }

    public boolean existsUsername(String username, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM sys_user WHERE username = ?";
        if (excludeId != null) {
            return queryCount(sql + " AND id <> ?", username, excludeId) > 0;
        }
        return queryCount(sql, username) > 0;
    }

    public boolean existsStudentNo(String studentNo, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM sys_user WHERE student_no = ?";
        if (excludeId != null) {
            return queryCount(sql + " AND id <> ?", studentNo, excludeId) > 0;
        }
        return queryCount(sql, studentNo) > 0;
    }

    /**
     * 管理端用户列表：关键字匹配登录名/姓名/学号，可按角色与状态过滤。
     */
    public List<User> findPage(String keyword, Long roleId, Integer status, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(keyword, roleId, status, params);
        params.add(size);
        params.add(offset);
        String sql = BASE_SELECT + where
                + """
                 ORDER BY u.id DESC LIMIT ? OFFSET ?
                """;
        return queryList(sql, User.class, params.toArray());
    }

    public long count(String keyword, Long roleId, Integer status) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(keyword, roleId, status, params);
        return queryCount("SELECT COUNT(*) FROM sys_user u " + where, params.toArray());
    }

    private String buildWhere(String keyword, Long roleId, Integer status, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (u.username LIKE ? OR u.real_name LIKE ? OR u.student_no LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (roleId != null && roleId > 0) {
            where.append(" AND u.role_id = ?");
            params.add(roleId);
        }
        if (status != null && status >= 0) {
            where.append(" AND u.status = ?");
            params.add(status);
        }
        return where.toString();
    }

    public long insert(Connection connection, User user) {
        String sql = """
                INSERT INTO sys_user (username, password, real_name, student_no, email, phone,
                                      avatar, role_id, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        return insert(connection, sql,
                user.getUsername(), user.getPassword(), user.getRealName(), user.getStudentNo(),
                user.getEmail(), user.getPhone(), user.getAvatar(), user.getRoleId(), user.getStatus());
    }

    public int updateProfile(User user) {
        String sql = """
                UPDATE sys_user
                   SET real_name = ?, student_no = ?, email = ?, phone = ?, avatar = ?
                 WHERE id = ?
                """;
        return update(sql, user.getRealName(), user.getStudentNo(), user.getEmail(),
                user.getPhone(), user.getAvatar(), user.getId());
    }

    public int updateByAdmin(User user) {
        String sql = """
                UPDATE sys_user
                   SET real_name = ?, student_no = ?, email = ?, phone = ?, role_id = ?, status = ?
                 WHERE id = ?
                """;
        return update(sql, user.getRealName(), user.getStudentNo(), user.getEmail(),
                user.getPhone(), user.getRoleId(), user.getStatus(), user.getId());
    }

    public int updatePassword(long id, String passwordHash) {
        return update("UPDATE sys_user SET password = ? WHERE id = ?", passwordHash, id);
    }

    public int touchLogin(long id, LocalDateTime time) {
        return update("UPDATE sys_user SET last_login_time = ? WHERE id = ?", time, id);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM sys_user");
    }

    public long countActive() {
        return queryCount("SELECT COUNT(*) FROM sys_user WHERE status = 1");
    }

    public long countByRole(String roleCode) {
        return queryCount("""
                SELECT COUNT(*) FROM sys_user u JOIN sys_role r ON r.id = u.role_id
                WHERE r.code = ? AND u.status = 1
                """, roleCode);
    }

    public List<User> findActiveStudents() {
        return queryList(BASE_SELECT + """
                 WHERE r.code = 'STUDENT' AND u.status = 1
                 ORDER BY u.student_no, u.id
                """, User.class);
    }

    public List<User> findActiveTeachers() {
        return queryList(BASE_SELECT + """
                 WHERE r.code = 'TEACHER' AND u.status = 1
                 ORDER BY u.id
                """, User.class);
    }
}
