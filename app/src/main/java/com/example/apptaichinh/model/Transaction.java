package com.example.apptaichinh.model;

import java.io.Serializable;
import java.util.Date;

public class Transaction implements Serializable {
    private String transactionId;
    private String userId;     // trường này để biết của ai
    private String type;      // INCOME hoặc EXPENSE
    private double amount;
    private String categoryId;
    private String categoryName;
    private String note;
    private String date;

    public Transaction() {
    }

    public Transaction(String transactionId, String userId, String type, double amount, String categoryId, String categoryName, String note, String date) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.note = note;
        this.date = date;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

}
