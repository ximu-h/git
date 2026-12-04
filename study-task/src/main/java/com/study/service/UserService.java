package com.study.service;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.PasswordUtil;
import com.study.common.Tx;
import com.study.common.Validation;
import com.study.dao.RoleDao;
import com.study.dao.UserDao;
import com.study.entity.Role;
import com.study.entity.User;
import java.util.List;
import javax.sql.DataSource;

/**
 * 用户管理业务：个人资料、管理端增改、启停用与重置密码。
 */
public class UserService {

    private final DataSource dataSource;
    private final UserDao userDao;
    private final RoleDao roleDao;

    public UserService(DataSource dataSource, UserDao userDao, RoleDao roleDao) {
        this.dataSource = dataSource;
        this.userDao = userDao;
        this.roleDao = roleDao;
    }

    public PageResult<User> page(String keyword, Long roleId, Integer status, int page, int size) {
        int safePage = Math.max(page, 1);
        long total = userDao.count(keyword, roleId, status);
        List<User> list = userDao.findPage(keyword, roleId, status, (safePage - 1) * size, size);
        list.forEach(user -> user.setPassword(null));
        return PageResult.of(list, total, safePage, size);
    }

    public User findById(long id) {
        return userDao.findById(id);
    }

    public List<Role> roles() {
        return roleDao.findAll();
    }

    public List<User> students() {
        List<User> students = userDao.findActiveStudents();
        students.forEach(user -> user.setPassword(null));
        return students;
    }

    public void updateProfile(long userId, String realName, String studentNo, String email, String phone) {
        if (realName == null || realName.trim().length() < 2) {
            throw new BusinessException("姓名至少 2 个字");
        }
        if (phone != null && !phone.isBlank() && !phone.matches("[0-9+\\- ]{6,20}")) {
            throw new BusinessException("手机号格式不正确");
        }
        if (email != null && !email.isBlank() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new BusinessException("邮箱格式不正确");
        }
        User user = new User();
        user.setId(userId);
        user.setRealName(realName.trim());
        user.setStudentNo(blankToNull(studentNo));
        user.setEmail(blankToNull(email));
        user.setPhone(blankToNull(phone));
        user.setAvatar(userDao.findById(userId).getAvatar());
        userDao.updateProfile(user);
    }

    public long createByAdmin(String username, String password, String realName, String studentNo,
                              String email, String phone, long roleId, int status) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_]{3,20}")) {
            throw new BusinessException("登录名需为 3-20 位字母、数字或下划线");
        }
        if (userDao.existsUsername(name, null)) {
            throw new BusinessException("登录名已存在");
        }
        String normalizedStudentNo = blankToNull(studentNo);
        if (normalizedStudentNo != null && userDao.existsStudentNo(normalizedStudentNo, null)) {
            throw new BusinessException("学号已被其他账号使用");
        }
        if (!Validation.email(email)) {
            throw new BusinessException("邮箱格式不正确");
        }
        if (!Validation.phone(phone)) {
            throw new BusinessException("手机号格式不正确");
        }
        Role role = requireRole(roleId);
        String raw = password == null || password.isBlank() ? "123456" : password;
        if (raw.length() < 6 || raw.length() > 32) {
            throw new BusinessException("初始密码长度需为 6-32 位");
        }
        User user = new User();
        user.setUsername(name);
        user.setPassword(PasswordUtil.hash(raw));
        user.setRealName(requireName(realName));
        user.setStudentNo(normalizedStudentNo);
        user.setEmail(blankToNull(email));
        user.setPhone(blankToNull(phone));
        user.setRoleId(role.getId());
        user.setStatus(status == 0 ? 0 : 1);
        return Tx.run(dataSource, connection -> userDao.insert(connection, user));
    }

    public void updateByAdmin(long id, String realName, String studentNo, String email, String phone,
                              long roleId, int status, long operatorId) {
        User target = userDao.findById(id);
        if (target == null) {
            throw new BusinessException("用户不存在", 404);
        }
        Role role = requireRole(roleId);
        if (id == operatorId && (roleId != target.getRoleId() || status == 0)) {
            throw new BusinessException("不能停用自己的账号或修改自己的角色");
        }
        boolean wasActiveAdmin = "ADMIN".equals(target.getRoleCode()) && target.isActive();
        boolean willBeActiveAdmin = "ADMIN".equals(role.getCode()) && status == 1;
        if (wasActiveAdmin && !willBeActiveAdmin && userDao.countByRole("ADMIN") <= 1) {
            throw new BusinessException("系统至少需要保留一名启用状态的管理员");
        }
        String normalizedStudentNo = blankToNull(studentNo);
        if (normalizedStudentNo != null && userDao.existsStudentNo(normalizedStudentNo, id)) {
            throw new BusinessException("学号已被其他账号使用");
        }
        if (!Validation.email(email)) {
            throw new BusinessException("邮箱格式不正确");
        }
        if (!Validation.phone(phone)) {
            throw new BusinessException("手机号格式不正确");
        }
        User user = new User();
        user.setId(id);
        user.setRealName(requireName(realName));
        user.setStudentNo(normalizedStudentNo);
        user.setEmail(blankToNull(email));
        user.setPhone(blankToNull(phone));
        user.setRoleId(roleId);
        user.setStatus(status == 0 ? 0 : 1);
        userDao.updateByAdmin(user);
    }

    public void toggleStatus(long id, long operatorId) {
        User target = userDao.findById(id);
        if (target == null) {
            throw new BusinessException("用户不存在", 404);
        }
        if (id == operatorId) {
            throw new BusinessException("不能停用自己的账号");
        }
        if (target.isActive() && "ADMIN".equals(target.getRoleCode())
                && userDao.countByRole("ADMIN") <= 1) {
            throw new BusinessException("系统至少需要保留一名启用状态的管理员");
        }
        target.setStatus(target.isActive() ? 0 : 1);
        userDao.updateByAdmin(target);
    }

    public void resetPassword(long id, String newPassword) {
        User target = userDao.findById(id);
        if (target == null) {
            throw new BusinessException("用户不存在", 404);
        }
        String raw = newPassword == null || newPassword.isBlank() ? "123456" : newPassword;
        if (raw.length() < 6 || raw.length() > 32) {
            throw new BusinessException("密码长度需为 6-32 位");
        }
        userDao.updatePassword(id, PasswordUtil.hash(raw));
    }

    private Role requireRole(long roleId) {
        Role role = roleDao.findById(roleId);
        if (role == null) {
            throw new BusinessException("所选角色不存在");
        }
        return role;
    }

    private String requireName(String realName) {
        if (realName == null || realName.trim().length() < 2) {
            throw new BusinessException("姓名至少 2 个字");
        }
        return realName.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
