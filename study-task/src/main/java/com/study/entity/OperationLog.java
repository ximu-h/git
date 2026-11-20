package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志，对应 operation_log。由 OperationLogFilter 与登录/登出逻辑写入。
 */
public class OperationLog implements Serializable {

    private Long id;
    private Long userId;
    private String username;
    private String roleCode;
    private String module;
    private String action;
    private String method;
    private String uri;
    private String params;
    private String ip;
    private Integer statusCode;
    private Integer success;
    private Integer durationMs;
    private LocalDateTime createTime;

    public String getCreateTimeText() {
        return Dates.format(createTime);
    }

    public boolean isSuccess() {
        return success != null && success == 1;
    }

    public String getResultText() {
        return isSuccess() ? "成功" : "失败";
    }

    public String getResultClass() {
        return isSuccess() ? "log-ok" : "log-fail";
    }

    public String getDurationText() {
        return (durationMs == null ? 0 : durationMs) + " ms";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public Integer getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Integer durationMs) {
        this.durationMs = durationMs;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
