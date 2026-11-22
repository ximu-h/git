package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.WebUtils;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台用户管理：查询、新增、编辑、启停用与重置密码。
 */
@WebServlet(name = "adminUserServlet", urlPatterns = "/admin/users/*")
public class AdminUserServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "", "/" -> list(req, resp);
                case "/new" -> {
                    req.setAttribute("roles", app().users().roles());
                    render(req, resp, "admin/user-form");
                }
                case "/edit" -> {
                    long id = WebUtils.requiredLong(req, "id", "用户");
                    User editUser = app().users().findById(id);
                    if (editUser == null) {
                        flash(req, "error", "用户不存在");
                        redirect(req, resp, "/admin/users");
                        return;
                    }
                    req.setAttribute("editUser", editUser);
                    req.setAttribute("roles", app().users().roles());
                    render(req, resp, "admin/user-form");
                }
                default -> notFound(req, resp, "用户管理页面不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/admin/users");
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtils.param(req, "keyword");
        Long roleId = WebUtils.longParam(req, "roleId");
        int statusValue = WebUtils.intParam(req, "status", -1);
        Integer status = statusValue < 0 ? null : statusValue;
        PageResult<User> page = app().users().page(keyword, roleId, status, page(req), size(req, 10));
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("roleId", roleId);
        req.setAttribute("status", status);
        req.setAttribute("roles", app().users().roles());
        render(req, resp, "admin/users");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = path(req);
        try {
            switch (path) {
                case "/create" -> {
                    app().users().createByAdmin(WebUtils.param(req, "username"),
                            WebUtils.param(req, "password"), WebUtils.param(req, "realName"),
                            WebUtils.param(req, "studentNo"), WebUtils.param(req, "email"),
                            WebUtils.param(req, "phone"),
                            WebUtils.requiredLong(req, "roleId", "角色"),
                            WebUtils.intParam(req, "status", 1));
                    flash(req, "success", "用户已创建，初始密码如未填写默认为 123456");
                    redirect(req, resp, "/admin/users");
                }
                case "/update" -> {
                    long id = WebUtils.requiredLong(req, "id", "用户");
                    app().users().updateByAdmin(id, WebUtils.param(req, "realName"),
                            WebUtils.param(req, "studentNo"), WebUtils.param(req, "email"),
                            WebUtils.param(req, "phone"),
                            WebUtils.requiredLong(req, "roleId", "角色"),
                            WebUtils.intParam(req, "status", 1), currentUser(req).getId());
                    flash(req, "success", "用户信息已更新");
                    redirect(req, resp, "/admin/users");
                }
                case "/toggle" -> {
                    long id = WebUtils.requiredLong(req, "id", "用户");
                    app().users().toggleStatus(id, currentUser(req).getId());
                    flash(req, "success", "用户状态已切换");
                    redirect(req, resp, "/admin/users");
                }
                case "/reset-password" -> {
                    long id = WebUtils.requiredLong(req, "id", "用户");
                    app().users().resetPassword(id, WebUtils.param(req, "newPassword"));
                    flash(req, "success", "密码已重置，请通知用户及时修改");
                    redirect(req, resp, "/admin/users");
                }
                default -> notFound(req, resp, "用户管理操作不存在：" + path);
            }
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            String id = WebUtils.param(req, "id");
            if ("/update".equals(path) && !id.isEmpty()) {
                redirect(req, resp, "/admin/users/edit?id=" + id);
            } else {
                redirect(req, resp, "/admin/users");
            }
        }
    }
}
