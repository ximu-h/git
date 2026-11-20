package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体，对应 sys_user。
 */
public class User implements Serializable {

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String studentNo;
    private String email;
    private String phone;
    private String avatar;
    private Long roleId;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联查询字段
    private String roleCode;
    private String roleName;
    private Long taskCount;
    private Long pendingCount;

    public boolean isAdmin() {
        return "ADMIN".equals(roleCode);
    }

    public boolean isTeacher() {
        return "TEACHER".equals(roleCode);
    }

    public boolean isStudent() {
        return "STUDENT".equals(roleCode);
    }

    public boolean isActive() {
        return status != null && status == 1;
    }

    public String getStatusText() {
        return isActive() ? "正常" : "停用";
    }

    public String getInitial() {
        if (realName != null && !realName.isBlank()) {
            return realName.substring(0, 1).toUpperCase();
        }
        return username == null || username.isBlank() ? "?" : username.substring(0, 1).toUpperCase();
    }

    public String getCreateTimeText() {
        return Dates.format(createTime);
    }

    public String getLastLoginText() {
        return lastLoginTime == null ? "从未登录" : Dates.format(lastLoginTime);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Long getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Long taskCount) {
        this.taskCount = taskCount;
    }

    public Long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(Long pendingCount) {
        this.pendingCount = pendingCount;
    }
}
