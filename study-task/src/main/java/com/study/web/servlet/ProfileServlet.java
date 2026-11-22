package com.study.web.servlet;

import com.study.common.BusinessException;
import com.study.common.WebUtils;
import com.study.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 个人中心：资料维护与修改密码，修改成功后同步刷新 Session 中的用户对象。
 */
@WebServlet(name = "profileServlet", urlPatterns = "/profile/*")
public class ProfileServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        User fresh = app().users().findById(user.getId());
        req.getSession().setAttribute(WebUtils.SESSION_USER, fresh);
        req.setAttribute("profileUser", fresh);
        if (fresh.isStudent()) {
            req.setAttribute("stats", app().stats().studentStats(fresh.getId(), 7));
        }
        render(req, resp, "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String path = path(req);
        try {
            if ("/password".equals(path)) {
                app().auth().changePassword(user.getId(), WebUtils.param(req, "oldPassword"),
                        WebUtils.param(req, "newPassword"), WebUtils.param(req, "confirmPassword"));
                flash(req, "success", "密码修改成功，请使用新密码重新登录");
                req.getSession().invalidate();
                redirect(req, resp, "/login");
                return;
            }
            app().users().updateProfile(user.getId(), WebUtils.param(req, "realName"),
                    WebUtils.param(req, "studentNo"), WebUtils.param(req, "email"),
                    WebUtils.param(req, "phone"));
            req.getSession().setAttribute(WebUtils.SESSION_USER, app().users().findById(user.getId()));
            flash(req, "success", "个人资料已更新");
            redirect(req, resp, "/profile");
        } catch (BusinessException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/profile");
        }
    }
}
