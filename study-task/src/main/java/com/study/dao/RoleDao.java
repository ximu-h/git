package com.study.dao;

import com.study.entity.Permission;
import com.study.entity.Role;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;

/**
 * 角色与权限数据访问。
 */
public class RoleDao extends DaoSupport {

    public RoleDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<Role> findAll() {
        return queryList("""
                SELECT r.id, r.code, r.name, r.description,
                       (SELECT COUNT(*) FROM sys_user u WHERE u.role_id = r.id) AS user_count
                FROM sys_role r
                ORDER BY r.id
                """, Role.class);
    }

    public Role findById(long id) {
        return queryOne("SELECT id, code, name, description FROM sys_role WHERE id = ?", Role.class, id);
    }

    public Role findByCode(String code) {
        return queryOne("SELECT id, code, name, description FROM sys_role WHERE code = ?", Role.class, code);
    }

    public List<Permission> findAllPermissions() {
        return queryList("""
                SELECT id, code, name, module FROM sys_permission ORDER BY id
                """, Permission.class);
    }

    public Set<Long> findPermissionIds(long roleId) {
        List<Map<String, Object>> rows = queryMaps("""
                SELECT permission_id FROM sys_role_permission WHERE role_id = ?
                """, roleId);
        Set<Long> ids = new LinkedHashSet<>();
        for (Map<String, Object> row : rows) {
            ids.add(((Number) row.get("permission_id")).longValue());
        }
        return ids;
    }

    /**
     * 一次性加载“角色编码 → 权限编码集合”，供 PermissionFilter 在内存中快速判断。
     */
    public Map<String, Set<String>> loadRolePermissions() {
        List<Map<String, Object>> rows = queryMaps("""
                SELECT r.code AS role_code, p.code AS permission_code
                FROM sys_role r
                JOIN sys_role_permission rp ON rp.role_id = r.id
                JOIN sys_permission p ON p.id = rp.permission_id
                ORDER BY r.id, p.id
                """);
        Map<String, Set<String>> result = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String role = String.valueOf(row.get("role_code"));
            String permission = String.valueOf(row.get("permission_code"));
            result.computeIfAbsent(role, key -> new LinkedHashSet<>()).add(permission);
        }
        return result;
    }

    public void replacePermissions(Connection connection, long roleId, List<Long> permissionIds) {
        update(connection, "DELETE FROM sys_role_permission WHERE role_id = ?", roleId);
        for (Long permissionId : permissionIds) {
            insert(connection, """
                    INSERT INTO sys_role_permission (role_id, permission_id) VALUES (?, ?)
                    """, roleId, permissionId);
        }
    }

    public long countUsers(long roleId) {
        return queryCount("SELECT COUNT(*) FROM sys_user WHERE role_id = ?", roleId);
    }
}
