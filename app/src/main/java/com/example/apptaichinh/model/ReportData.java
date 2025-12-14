package com.example.apptaichinh.model;

public class ReportData {
    private String reportId;      // Mã báo cáo
    private String startDate;
    private String endDate;
    private double totalIncome;
    private double totalExpense;
    private double balance;

    public ReportData(String reportId, String startDate, String endDate, double totalIncome, double totalExpense) {
        this.reportId = reportId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = totalIncome - totalExpense;
    }

    // Getters
    public double getTotalIncome() { return totalIncome; }
    public double getTotalExpense() { return totalExpense; }
    public double getBalance() { return balance; }
}