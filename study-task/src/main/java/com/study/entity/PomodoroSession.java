package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 番茄钟专注记录，对应 pomodoro_session。
 */
public class PomodoroSession implements Serializable {

    private Long id;
    private Long userId;
    private Long taskId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMin;
    private String status;
    private LocalDateTime createTime;
    private String taskTitle;

    public String getStatusLabel() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "RUNNING" -> "进行中";
            case "COMPLETED" -> "已完成";
            case "CANCELED" -> "已取消";
            default -> status;
        };
    }

    public String getStatusClass() {
        return switch (status == null ? "" : status) {
            case "COMPLETED" -> "pill-approved";
            case "RUNNING" -> "pill-doing";
            default -> "pill-canceled";
        };
    }

    public String getStartTimeText() {
        return Dates.format(startTime);
    }

    public String getEndTimeText() {
        return Dates.format(endTime);
    }

    /** 供前端倒计时使用的 ISO 时间。 */
    public String getEndTimeIso() {
        return endTime == null ? "" : endTime.toString();
    }

    public String getDurationText() {
        return Dates.formatDuration(durationMin == null ? 0 : durationMin);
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

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }
}
