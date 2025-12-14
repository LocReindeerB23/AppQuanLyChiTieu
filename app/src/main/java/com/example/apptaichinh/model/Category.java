package com.example.apptaichinh.model;

import java.io.Serializable;

public class Category implements Serializable {
    private String categoryId;
    private String userId;
    private String name;
    private String type;         // "Thu" hoặc "Chi"
    private String iconName;     // Tên icon trong drawable (vd: "ic_food")

    public Category() {
    }

    public Category(String categoryId, String userId, String name, String type, String iconName) {
        this.categoryId = categoryId;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.iconName = iconName;
    }

    // Getters và Setters
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }
}