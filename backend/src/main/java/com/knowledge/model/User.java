package com.knowledge.model;

import com.knowledge.model.enums.UserRole;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String id;
    private String username;
    private String name;
    private String department;
    private UserRole role;
    private List<String> favoriteDocuments;

    public User() {
        this.favoriteDocuments = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public List<String> getFavoriteDocuments() { return favoriteDocuments; }
    public void setFavoriteDocuments(List<String> favoriteDocuments) { this.favoriteDocuments = favoriteDocuments; }
}
