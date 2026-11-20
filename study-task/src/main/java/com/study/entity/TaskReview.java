package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审核记录，对应 task_review。每次通过/驳回都会留痕，可追溯。
 */
public class TaskReview implements Serializable {

    private Long id;
    private Long taskId;
    private Long studentId;
    private Long reviewerId;
    private String action;
    private String fromStatus;
    private String toStatus;
    private String comment;
    private LocalDateTime createTime;

    // 关联查询字段
    private String taskTitle;
    private String studentName;
    private String reviewerName;

    public String getActionLabel() {
        return "APPROVE".equals(action) ? "审核通过" : "审核驳回";
    }

    public String getActionClass() {
        return "APPROVE".equals(action) ? "review-ok" : "review-reject";
    }

    public String getFromStatusLabel() {
        return statusLabel(fromStatus);
    }

    public String getToStatusLabel() {
        return statusLabel(toStatus);
    }

    private String statusLabel(String value) {
        if (value == null) {
            return "";
        }
        return switch (value) {
            case "TODO" -> "待开始";
            case "DOING" -> "进行中";
            case "PENDING" -> "待审核";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已驳回";
            case "CANCELED" -> "已取消";
            default -> value;
        };
    }

    public String getCreateTimeText() {
        return Dates.format(createTime);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(String fromStatus) {
        this.fromStatus = fromStatus;
    }

    public String getToStatus() {
        return toStatus;
    }

    public void setToStatus(String toStatus) {
        this.toStatus = toStatus;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }
}
