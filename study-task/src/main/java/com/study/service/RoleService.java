package com.study.service;

import com.study.common.BusinessException;
import com.study.common.Tx;
import com.study.dao.RoleDao;
import com.study.entity.Permission;
import com.study.entity.Role;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;

/**
 * 角色与权限业务：角色列表、权限矩阵读取与保存。
 */
public class RoleService {

    private final DataSource dataSource;
    private final RoleDao roleDao;

    public RoleService(DataSource dataSource, RoleDao roleDao) {
        this.dataSource = dataSource;
        this.roleDao = roleDao;
    }

    public List<Role> roles() {
        return roleDao.findAll();
    }

    public Role find(long id) {
        Role role = roleDao.findById(id);
        if (role == null) {
            throw new BusinessException("角色不存在", 404);
        }
        return role;
    }

    public List<Permission> allPermissions() {
        return roleDao.findAllPermissions();
    }

    public Set<Long> permissionIds(long roleId) {
        return new HashSet<>(roleDao.findPermissionIds(roleId));
    }

    public void savePermissions(long roleId, List<Long> permissionIds) {
        Role role = find(roleId);
        Set<Long> requested = permissionIds == null ? Set.of() : new HashSet<>(permissionIds);
        List<Permission> all = roleDao.findAllPermissions();
        Set<Long> valid = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (Permission permission : all) {
            if (requested.contains(permission.getId())) {
                valid.add(permission.getId());
                codes.add(permission.getCode());
            }
        }
        if (valid.isEmpty()) {
            throw new BusinessException("角色至少需要保留一个权限");
        }
        if ("ADMIN".equals(role.getCode())
                && (!codes.contains("admin:role") || !codes.contains("admin:dashboard"))) {
            throw new BusinessException("管理员角色必须保留「角色权限」与「管理看板」权限");
        }
        Tx.run(dataSource, connection -> {
            roleDao.replacePermissions(connection, roleId, List.copyOf(valid));
            return null;
        });
    }
}
