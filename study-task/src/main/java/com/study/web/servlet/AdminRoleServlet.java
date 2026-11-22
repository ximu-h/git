package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.entity.Permission;
import com.study.entity.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色权限管理：左侧角色，右侧按模块分组的权限矩阵。
 */
@WebServlet(name = "adminRoleServlet", urlPatterns = "/admin/roles/*")
public class AdminRoleServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Role> roles = app().roles().roles();
        long roleId = WebUtils.longParam(req, "roleId") == null
                ? (roles.isEmpty() ? 0 : roles.get(0).getId())
                : WebUtils.longParam(req, "roleId");
        Role selected = roleId == 0 ? null : app().roles().find(roleId);
        Set<Long> granted = roleId == 0 ? Set.of() : app().roles().permissionIds(roleId);
        Map<String, List<Permission>> grouped = new LinkedHashMap<>();
        for (Permission permission : app().roles().allPermissions()) {
            grouped.computeIfAbsent(permission.getModule(), key -> new ArrayList<>()).add(permission);
        }
        req.setAttribute("roles", roles);
        req.setAttribute("selectedRole", selected);
        req.setAttribute("grantedIds", granted);
        req.setAttribute("permissionGroups", grouped);
        render(req, resp, "admin/roles");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        if (!"/save".equals(path)) {
            notFound(req, resp, "角色权限操作不存在：" + path);
            return;
        }
        long roleId = 0;
        try {
            roleId = WebUtils.requiredLong(req, "roleId", "角色");
            String[] values = req.getParameterValues("permissionIds");
            List<Long> ids = new ArrayList<>();
            if (values != null) {
                for (String value : values) {
                    try {
                        ids.add(Long.parseLong(value));
                    } catch (NumberFormatException ignored) {
                        // 忽略非法权限编号
                    }
                }
            }
            app().roles().savePermissions(roleId, ids);
            flash(req, "success", "角色权限已保存，相关账号重新登录后生效");
            redirect(req, resp, "/admin/roles?roleId=" + roleId);
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, roleId == 0 ? "/admin/roles" : "/admin/roles?roleId=" + roleId);
        }
    }
}
