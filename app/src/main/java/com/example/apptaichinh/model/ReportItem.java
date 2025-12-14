package com.example.apptaichinh.model;

public class ReportItem {
    private String name;
    private long amount;
    private int color; // Màu sắc hiển thị (trùng màu biểu đồ)

    public ReportItem(String name, long amount, int color) {
        this.name = name;
        this.amount = amount;
        this.color = color;
    }

    public String getName() { return name; }
    public long getAmount() { return amount; }
    public int getColor() { return color; }
}