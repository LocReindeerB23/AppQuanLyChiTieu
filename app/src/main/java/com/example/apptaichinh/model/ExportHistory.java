package com.example.apptaichinh.model;

import java.io.Serializable;

public class ExportHistory implements Serializable {
    private String exportId;     // Mã xuất
    private String userId;
    private String format;       // "PDF" hoặc "Excel"
    private String timeRange;    // "Tháng 10/2025"
    private String filePath;     // Đường dẫn file trong điện thoại
    private String createdDate;  // Ngày xuất file

    public ExportHistory() { }

    public ExportHistory(String exportId, String userId, String format, String timeRange, String filePath, String createdDate) {
        this.exportId = exportId;
        this.userId = userId;
        this.format = format;
        this.timeRange = timeRange;
        this.filePath = filePath;
        this.createdDate = createdDate;
    }

    // Getters và Setters cơ bản...
    public String getFormat() { return format; }
    public String getTimeRange() { return timeRange; }
    public String getFilePath() { return filePath; }
}