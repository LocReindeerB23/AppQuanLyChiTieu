package com.example.apptaichinh.Activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.Adapter.MonthlySummaryAdapter;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.MonthlySummary;
import com.example.apptaichinh.model.Transaction;
import com.example.apptaichinh.utils.ChartUltils;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportDetail extends AppCompatActivity {

    private BarChart barChart;
    private RecyclerView recyclerMonthlySummary;
    private TextView tvTitle;
    private ImageView btnBack;

    private List<MonthlySummary> monthlySummaryList = new ArrayList<>();
    private MonthlySummaryAdapter adapter;

    // Các biến nhận từ màn hình trước
    private String categoryName;
    private int categoryColor;
    private int selectedYear;
    private String transactionType; // "Thu" hoặc "Chi"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_report_detail);

        // Nhận dữ liệu từ Intent
        if (getIntent() != null) {
            categoryName = getIntent().getStringExtra("CATEGORY_NAME");
            categoryColor = getIntent().getIntExtra("CATEGORY_COLOR", 0);
            selectedYear = getIntent().getIntExtra("YEAR", 2025);
            transactionType = getIntent().getStringExtra("TYPE");
        }

        initViews();

        // Setup tiêu đề và màu sắc
        tvTitle.setText(categoryName + " (" + selectedYear + ")");
        tvTitle.setTextColor(categoryColor);

        btnBack.setOnClickListener(v -> finish());

        // Load dữ liệu
        loadDataFromFirebase();
    }

    private void initViews() {
        barChart = findViewById(R.id.barChart);
        recyclerMonthlySummary = findViewById(R.id.recyclerMonthlySummary);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);

        recyclerMonthlySummary.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadDataFromFirebase() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseStoreManager.getInstance().getTransactionsByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Transaction>>() {
            @Override
            public void onSuccess(List<Transaction> data) {
                processData(data);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ReportDetail.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processData(List<Transaction> allTransactions) {
        // Mảng lưu tổng tiền 12 tháng
        float[] monthlyTotals = new float[12];

        // Tính tổng tiền
        for (Transaction t : allTransactions) {
            if (!t.getType().equals(transactionType)) continue;
            if (!t.getCategoryName().equals(categoryName)) continue;

            try {
                String[] parts = t.getDate().split("/");
                int month = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);

                if (year == selectedYear) {
                    monthlyTotals[month - 1] += (float) t.getAmount();
                }
            } catch (Exception e) {
                // Bỏ qua lỗi
            }
        }

        monthlySummaryList.clear();
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, monthlyTotals[i]));
            monthlySummaryList.add(new MonthlySummary("Tháng " + (i + 1), (long) monthlyTotals[i]));
        }

        List<String> months = Arrays.asList(
                "T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8", "T9", "T10", "T11", "T12"
        );

        ChartUltils.setupBarChart(barChart, entries, months, categoryColor);
        adapter = new MonthlySummaryAdapter(monthlySummaryList);
        recyclerMonthlySummary.setAdapter(adapter);
    }
}