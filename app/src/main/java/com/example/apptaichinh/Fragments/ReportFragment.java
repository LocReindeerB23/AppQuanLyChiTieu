package com.example.apptaichinh.Fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.Activities.ReportDetail;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Transaction;
import com.example.apptaichinh.utils.ChartUltils;
import com.example.apptaichinh.Adapter.ReportItemAdapter;
import com.example.apptaichinh.model.ReportItem;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportFragment extends Fragment {

    private TextView tvMonthYear, tvIncome, tvExpense, tvBalance, tabExpense, tabIncome;
    private ImageView btnPrevMonth, btnNextMonth;
    private PieChart pieChart;
    private RecyclerView recyclerReport;
    private boolean showingExpense = true;
    private int currentMonth, currentYear;

    private ReportItemAdapter adapter;

    private List<Transaction> allTransactions = new ArrayList<>();

    public ReportFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_report, container, false);
        initViews(v);
        initTime();
        initRecycler();
        setupListeners();
        loadDataFromFirebase();

        return v;
    }

    private void initViews(View v) {
        tvMonthYear = v.findViewById(R.id.tvMonthYear);
        tvIncome = v.findViewById(R.id.tvIncome);
        tvExpense = v.findViewById(R.id.tvExpense);
        tvBalance = v.findViewById(R.id.tvBalance);
        btnPrevMonth = v.findViewById(R.id.btnPrevMonth);
        btnNextMonth = v.findViewById(R.id.btnNextMonth);
        pieChart = v.findViewById(R.id.pieChart);
        recyclerReport = v.findViewById(R.id.recyclerDetails);
        tabExpense = v.findViewById(R.id.tabExpense);
        tabIncome = v.findViewById(R.id.tabIncome);
    }

    private void initTime() {
        Calendar c = Calendar.getInstance();
        currentMonth = c.get(Calendar.MONTH) + 1;
        currentYear = c.get(Calendar.YEAR);
    }

    private void initRecycler(){
        recyclerReport.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReportItemAdapter(new ArrayList<>(), item -> {
            Intent intent = new Intent(getContext(), ReportDetail.class);
            intent.putExtra("CATEGORY_NAME", item.getName());
            intent.putExtra("CATEGORY_COLOR", item.getColor());
            intent.putExtra("YEAR", currentYear);
            intent.putExtra("TYPE", showingExpense ? "Chi" : "Thu");
            startActivity(intent);
        });
        recyclerReport.setAdapter(adapter);
    }

    private void setupListeners() {
        btnPrevMonth.setOnClickListener(v -> changeMonth(-1));
        btnNextMonth.setOnClickListener(v -> changeMonth(1));
        tvMonthYear.setOnClickListener(v -> showMonthYearPicker());

        tabExpense.setOnClickListener(v -> {
            showingExpense = true;
            updateUI();
        });

        tabIncome.setOnClickListener(v -> {
            showingExpense = false;
            updateUI();
        });
    }

    private void changeMonth(int diff) {
        currentMonth += diff;
        if (currentMonth < 1) {
            currentMonth = 12;
            currentYear--;
        } else if (currentMonth > 12) {
            currentMonth = 1;
            currentYear++;
        }
        updateUI();
    }

    private void loadDataFromFirebase(){
        String userId = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();
        if(userId == null) return;

        FirebaseStoreManager.getInstance().getTransactionsByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Transaction>>() {
            @Override
            public void onSuccess(List<Transaction> data) {
                allTransactions.clear();
                allTransactions.addAll(data);
                updateUI();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (getContext() == null) return;
        tvMonthYear.setText("Tháng " + currentMonth + ", " + currentYear);
        List<Transaction> monthList = filterByMonth();

        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : monthList){
            if (t.getType().equals("Thu"))
                totalIncome += t.getAmount();
            else
                totalExpense += t.getAmount();
        }

        double balance = totalIncome - totalExpense;
        DecimalFormat df = new DecimalFormat("#,###");

        tvIncome.setText("+ " + df.format(totalIncome) + "đ");
        tvExpense.setText("- " + df.format(totalExpense) + "đ");

        String sign = balance >= 0 ? "+" : "";
        tvBalance.setText(sign + df.format(balance) + "đ");
        tvBalance.setTextColor(balance >= 0 ? ContextCompat.getColor(getContext(), R.color.green) : Color.RED);

        updateTabColors();
        setupPieChart(monthList);
        setupRecyclerData(monthList);
    }

    private List<Transaction> filterByMonth(){
        List<Transaction> list = new ArrayList<>();
        for (Transaction t : allTransactions){
            try {
                String[] parts = t.getDate().split("/");
                int m = Integer.parseInt(parts[1]);
                int y = Integer.parseInt(parts[2]);
                if (m == currentMonth && y == currentYear) list.add(t);
            } catch (Exception e) {
                // Bỏ qua lỗi định dạng ngày
            }
        }
        return list;
    }

    private void updateTabColors() {
        if (showingExpense) {
            tabExpense.setTextColor(Color.RED);
            tabIncome.setTextColor(Color.GRAY);
        } else {
            tabIncome.setTextColor(ContextCompat.getColor(getContext(), R.color.green));
            tabExpense.setTextColor(Color.GRAY);
        }
    }

    private void setupPieChart(List<Transaction> monthList) {
        pieChart.clear();
        List<PieEntry> entries = new ArrayList<>();
        Map<String, Float> map = new HashMap<>();

        for (Transaction t : monthList){
            String typeCheck = showingExpense ? "Chi" : "Thu";
            if (!t.getType().equals(typeCheck)) continue;
            map.put(t.getCategoryName(), map.getOrDefault(t.getCategoryName(), 0f) + (float) t.getAmount());
        }

        for (String cat: map.keySet()){
            entries.add(new PieEntry(map.get(cat), cat));
        }

        if (entries.isEmpty()) {
            pieChart.setCenterText("Không có dữ liệu");
            return;
        }

        ChartUltils.setupPieChart(pieChart, entries);
        pieChart.setCenterText(showingExpense ? "Chi tiêu" : "Thu nhập");
    }

    // Hàm hiển thị Dialog chọn Tháng/Năm
    private void showMonthYearPicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_month_year_picker, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Ánh xạ View
        NumberPicker npMonth = dialogView.findViewById(R.id.npMonth);
        NumberPicker npYear = dialogView.findViewById(R.id.npYear);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSelect = dialogView.findViewById(R.id.btnSelect);

        npMonth.setMinValue(1);
        npMonth.setMaxValue(12);
        npMonth.setValue(currentMonth);
        npMonth.setWrapSelectorWheel(true);

        int thisYear = Calendar.getInstance().get(Calendar.YEAR);
        npYear.setMinValue(thisYear - 10);
        npYear.setMaxValue(thisYear + 10);
        npYear.setValue(currentYear);
        npYear.setWrapSelectorWheel(false);

        // Xử lý nút Chọn
        btnSelect.setOnClickListener(v -> {
            currentMonth = npMonth.getValue();
            currentYear = npYear.getValue();
            updateUI();
            dialog.dismiss();
        });

        // Xử lý nút Hủy
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void setupRecyclerData(List<Transaction> list) {
        Map<String, Long> map = new HashMap<>();
        List<ReportItem> reportList = new ArrayList<>();

        for (Transaction t : list){
            String typeCheck = showingExpense ? "Chi" : "Thu";
            if (!t.getType().equals(typeCheck)) continue;

            map.put(t.getCategoryName(), map.getOrDefault(t.getCategoryName(), 0L) + (long) t.getAmount());
        }

        for (String cat : map.keySet()){
            int color = ChartUltils.getColorByCategory(cat);
            reportList.add(new ReportItem(cat, map.get(cat), color));
        }

        adapter.updateData(reportList);
    }
}