package com.study.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务标签，对应 tag。标签属于个人，任务与标签为多对多。
 */
public class Tag implements Serializable {

    private Long id;
    private Long userId;
    private String name;
    private String color;
    private LocalDateTime createTime;
    private boolean selected;

    public String getColorOrDefault() {
        return color == null || color.isBlank() ? "#5b6a83" : color;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
