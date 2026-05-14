package com.knowledge.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Category {
    private String id;
    private String name;
    private String description;
    private List<String> visibleDepartments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Category() {
        this.visibleDepartments = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getVisibleDepartments() { return visibleDepartments; }
    public void setVisibleDepartments(List<String> visibleDepartments) { this.visibleDepartments = visibleDepartments; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
