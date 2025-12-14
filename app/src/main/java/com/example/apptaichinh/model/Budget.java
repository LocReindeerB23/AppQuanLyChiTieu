package com.example.apptaichinh.model;

import java.io.Serializable;
import com.google.firebase.firestore.Exclude;

public class Budget implements Serializable {
    private String budgetId;
    private String userId;
    private String categoryId;
    private String categoryName;
    private double limitAmount;  // Số tiền tối đa được chi (Hạn mức)
    private double currentSpent; // Số tiền đã chi (để hiện Progress bar)
    private String startDate;    // Ngày bắt đầu (dd/MM/yyyy)
    private String endDate;      // Ngày kết thúc (dd/MM/yyyy)

    public Budget() {
    }

    public Budget(String budgetId, String userId, String categoryId, String categoryName, double limitAmount, String startDate, String endDate) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.limitAmount = limitAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.currentSpent = 0; // Mặc định khi mới tạo là chưa chi tiêu
    }

    public Budget(String budgetId, String userId, String categoryId, String categoryName, double limitAmount, double currentSpent, String startDate, String endDate) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.limitAmount = limitAmount;
        this.currentSpent = currentSpent;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters và Setters
    public String getBudgetId() { return budgetId; }
    public void setBudgetId(String budgetId) { this.budgetId = budgetId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }

    public double getCurrentSpent() { return currentSpent; }
    public void setCurrentSpent(double currentSpent) { this.currentSpent = currentSpent; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    // Logic tính phần trăm hiển thị
    @Exclude
    public int getProgressPercentage() {
        if (limitAmount == 0) return 0;
        int percent = (int) ((currentSpent / limitAmount) * 100);
        return Math.min(percent, 100);
    }
}