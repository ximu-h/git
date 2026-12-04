package com.study.service;

import com.study.common.BusinessException;
import com.study.common.PasswordUtil;
import com.study.common.Tx;
import com.study.common.Validation;
import com.study.dao.RoleDao;
import com.study.dao.UserDao;
import com.study.entity.Role;
import com.study.entity.User;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

/**
 * 登录认证、注册与密码修改。认证只接受 BCrypt 散列比对，不保存明文密码。
 */
public class AuthService {

    public record LoginResult(User user, Set<String> permissions) {
    }

    private final DataSource dataSource;
    private final UserDao userDao;
    private final RoleDao roleDao;

    public AuthService(DataSource dataSource, UserDao userDao, RoleDao roleDao) {
        this.dataSource = dataSource;
        this.userDao = userDao;
        this.roleDao = roleDao;
    }

    public LoginResult login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new BusinessException("请输入用户名和密码");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("用户名或密码错误，请重新输入");
        }
        if (!user.isActive()) {
            throw new BusinessException("账号已被停用，请联系系统管理员");
        }
        LocalDateTime now = LocalDateTime.now();
        userDao.touchLogin(user.getId(), now);
        user.setLastLoginTime(now);
        user.setPassword(null);
        return new LoginResult(user, permissionsFor(user.getRoleCode()));
    }

    public Set<String> permissionsFor(String roleCode) {
        Set<String> permissions = roleDao.loadRolePermissions().get(roleCode);
        return permissions == null ? new LinkedHashSet<>() : new LinkedHashSet<>(permissions);
    }

    /** 学生自助注册：只能注册为学生角色，默认启用。 */
    public LoginResult register(String username, String rawPassword, String confirmPassword,
                                String realName, String studentNo, String email) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_]{3,20}")) {
            throw new BusinessException("登录名需为 3-20 位字母、数字或下划线");
        }
        if (rawPassword == null || rawPassword.length() < 6 || rawPassword.length() > 32) {
            throw new BusinessException("密码长度需为 6-32 位");
        }
        if (!rawPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (realName == null || realName.trim().length() < 2) {
            throw new BusinessException("请填写真实姓名（至少 2 个字）");
        }
        if (userDao.existsUsername(name, null)) {
            throw new BusinessException("登录名已被占用，请更换一个");
        }
        String normalizedStudentNo = blankToNull(studentNo);
        if (normalizedStudentNo != null && userDao.existsStudentNo(normalizedStudentNo, null)) {
            throw new BusinessException("学号已被其他账号使用");
        }
        if (!Validation.email(email)) {
            throw new BusinessException("邮箱格式不正确");
        }
        Role studentRole = roleDao.findByCode("STUDENT");
        if (studentRole == null) {
            throw new BusinessException("系统缺少 STUDENT 角色，请联系管理员", 500);
        }
        User user = new User();
        user.setUsername(name);
        user.setPassword(PasswordUtil.hash(rawPassword));
        user.setRealName(realName.trim());
        user.setStudentNo(normalizedStudentNo);
        user.setEmail(blankToNull(email));
        user.setRoleId(studentRole.getId());
        user.setStatus(1);
        long id = Tx.run(dataSource, connection -> userDao.insert(connection, user));
        User saved = userDao.findById(id);
        saved.setPassword(null);
        return new LoginResult(saved, permissionsFor("STUDENT"));
    }

    public void changePassword(long userId, String oldPassword, String newPassword, String confirmPassword) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在", 404);
        }
        if (!PasswordUtil.matches(oldPassword == null ? "" : oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 32) {
            throw new BusinessException("新密码长度需为 6-32 位");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        if (newPassword.equals(oldPassword)) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userDao.updatePassword(userId, PasswordUtil.hash(newPassword));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
