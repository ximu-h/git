package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学习任务实体，对应 study_task。
 *
 * 状态流转：
 * TODO → DOING → PENDING → APPROVED
 *                    ↘ REJECTED → DOING / PENDING
 * TODO/DOING/REJECTED → CANCELED
 */
public class StudyTask implements Serializable {

    private Long id;
    private Long studentId;
    private Long publisherId;
    private String origin;
    private Long courseId;
    private String title;
    private String description;
    private String priority;
    private String status;
    private LocalDate planDate;
    private LocalDateTime dueTime;
    private Integer estimateMin;
    private Integer actualMin;
    private LocalDateTime submitTime;
    private LocalDateTime finishTime;
    private Long reviewerId;
    private LocalDateTime lastReviewTime;
    private String lastReviewComment;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联查询字段
    private String studentName;
    private String studentNo;
    private String courseName;
    private String reviewerName;
    private String publisherName;
    private String publisherRole;
    private Long tagCount;

    /** 教师发布的任务，学生只能执行与提交，不能编辑或删除。 */
    public boolean isTeacherPublished() {
        return "TEACHER".equals(origin);
    }

    public String getOriginLabel() {
        return isTeacherPublished() ? "教师发布" : "学生自建";
    }

    public String getOriginClass() {
        return isTeacherPublished() ? "pill-pending" : "pill-todo";
    }

    public String getStatusLabel() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "TODO" -> "待开始";
            case "DOING" -> "进行中";
            case "PENDING" -> "待审核";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已驳回";
            case "CANCELED" -> "已取消";
            default -> status;
        };
    }

    public String getStatusClass() {
        if (status == null) {
            return "pill-todo";
        }
        return switch (status) {
            case "DOING" -> "pill-doing";
            case "PENDING" -> "pill-pending";
            case "APPROVED" -> "pill-approved";
            case "REJECTED" -> "pill-rejected";
            case "CANCELED" -> "pill-canceled";
            default -> "pill-todo";
        };
    }

    public String getPriorityLabel() {
        if (priority == null) {
            return "中";
        }
        return switch (priority) {
            case "HIGH" -> "高";
            case "LOW" -> "低";
            default -> "中";
        };
    }

    public String getPriorityClass() {
        if (priority == null) {
            return "pill-medium";
        }
        return switch (priority) {
            case "HIGH" -> "pill-high";
            case "LOW" -> "pill-low";
            default -> "pill-medium";
        };
    }

    /** 有截止时间、未到终态且已经超时。 */
    public boolean isOverdue() {
        if (dueTime == null || status == null) {
            return false;
        }
        boolean terminal = "APPROVED".equals(status) || "CANCELED".equals(status);
        return !terminal && dueTime.isBefore(LocalDateTime.now());
    }

    public boolean isEditable() {
        return "TODO".equals(status) || "DOING".equals(status) || "REJECTED".equals(status);
    }

    /** 教师可修改自己发布、且尚未通过或取消的任务。 */
    public boolean isTeacherEditable() {
        return isTeacherPublished()
                && ("TODO".equals(status) || "DOING".equals(status)
                || "PENDING".equals(status) || "REJECTED".equals(status));
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isApproved() {
        return "APPROVED".equals(status);
    }

    public String getPlanDateText() {
        return Dates.format(planDate);
    }

    public String getPlanDateInput() {
        return planDate == null ? "" : planDate.toString();
    }

    public String getDueTimeText() {
        return Dates.format(dueTime);
    }

    public String getDueTimeInput() {
        return Dates.input(dueTime);
    }

    public String getCreateTimeText() {
        return Dates.format(createTime);
    }

    public String getSubmitTimeText() {
        return Dates.format(submitTime);
    }

    public String getFinishTimeText() {
        return Dates.format(finishTime);
    }

    public String getLastReviewTimeText() {
        return Dates.format(lastReviewTime);
    }

    public String getEstimateText() {
        return Dates.formatDuration(estimateMin == null ? 0 : estimateMin);
    }

    public String getActualText() {
        return Dates.formatDuration(actualMin == null ? 0 : actualMin);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getPlanDate() {
        return planDate;
    }

    public void setPlanDate(LocalDate planDate) {
        this.planDate = planDate;
    }

    public LocalDateTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDateTime dueTime) {
        this.dueTime = dueTime;
    }

    public Integer getEstimateMin() {
        return estimateMin;
    }

    public void setEstimateMin(Integer estimateMin) {
        this.estimateMin = estimateMin;
    }

    public Integer getActualMin() {
        return actualMin;
    }

    public void setActualMin(Integer actualMin) {
        this.actualMin = actualMin;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(LocalDateTime submitTime) {
        this.submitTime = submitTime;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(LocalDateTime finishTime) {
        this.finishTime = finishTime;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public LocalDateTime getLastReviewTime() {
        return lastReviewTime;
    }

    public void setLastReviewTime(LocalDateTime lastReviewTime) {
        this.lastReviewTime = lastReviewTime;
    }

    public String getLastReviewComment() {
        return lastReviewComment;
    }

    public void setLastReviewComment(String lastReviewComment) {
        this.lastReviewComment = lastReviewComment;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public String getPublisherRole() {
        return publisherRole;
    }

    public void setPublisherRole(String publisherRole) {
        this.publisherRole = publisherRole;
    }

    public Long getTagCount() {
        return tagCount;
    }

    public void setTagCount(Long tagCount) {
        this.tagCount = tagCount;
    }
}
