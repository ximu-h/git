package com.study.entity;

import com.study.common.Dates;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统公告，对应 notice。
 */
public class Notice implements Serializable {

    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer pinned;
    private Integer status;
    private Long publisherId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String publisherName;

    public boolean isPinned() {
        return pinned != null && pinned == 1;
    }

    public boolean isPublished() {
        return status != null && status == 1;
    }

    public String getTypeLabel() {
        if (type == null) {
            return "系统";
        }
        return switch (type) {
            case "COURSE" -> "课程";
            case "REVIEW" -> "审核";
            default -> "系统";
        };
    }

    public String getTypeClass() {
        if (type == null) {
            return "notice-system";
        }
        return switch (type) {
            case "COURSE" -> "notice-course";
            case "REVIEW" -> "notice-review";
            default -> "notice-system";
        };
    }

    public String getSummary() {
        if (content == null) {
            return "";
        }
        String flat = content.replaceAll("\\s+", " ").trim();
        return flat.length() > 90 ? flat.substring(0, 90) + "…" : flat;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getPinned() {
        return pinned;
    }

    public void setPinned(Integer pinned) {
        this.pinned = pinned;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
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

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }
}
