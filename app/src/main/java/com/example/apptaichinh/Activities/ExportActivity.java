package com.example.apptaichinh.Activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.ExportHistory;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportActivity extends AppCompatActivity {

    private RadioGroup rgTime, rgFormat;
    private RadioButton rbMonth, rbPDF;
    private Spinner spnTimeSelect;
    private Button btnConfirm;
    private android.widget.ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export_report);

        initViews();
        setupSpinnerData();

        // Xử lý khi đổi loại thời gian (Tháng/Năm) -> Load lại Spinner
        rgTime.setOnCheckedChangeListener((group, checkedId) -> setupSpinnerData());

        btnConfirm.setOnClickListener(v -> handleExport());
    }

    private void initViews() {
        rgTime = findViewById(R.id.rgTime);
        rgFormat = findViewById(R.id.rgFormat);
        rbMonth = findViewById(R.id.rbMonth);
        rbPDF = findViewById(R.id.rbPDF);
        spnTimeSelect = findViewById(R.id.spnTimeSelect);
        btnConfirm = findViewById(R.id.btnConfirmExport);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupSpinnerData() {
        List<String> timeList = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        if (rbMonth.isChecked()) {
            // Nếu chọn theo Tháng: Sinh ra 12 tháng của năm nay
            for (int i = 1; i <= 12; i++) {
                timeList.add("Tháng " + i + "/" + currentYear);
            }
        } else {
            // Nếu chọn theo Năm: Sinh ra 5 năm gần đây
            for (int i = 0; i < 5; i++) {
                timeList.add("Năm " + (currentYear - i));
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnTimeSelect.setAdapter(adapter);
    }

    private void handleExport() {
        // Lấy thông tin
        String timeRange = spnTimeSelect.getSelectedItem().toString();
        String format = rbPDF.isChecked() ? "PDF" : "Excel";
        String userId = FirebaseAuth.getInstance().getUid();

        // Giả lập đường dẫn file
        String mockFilePath = "/Downloads/BaoCao_" + System.currentTimeMillis() + "." + format.toLowerCase();

        // Ngày tạo
        String createdDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        //Tạo đối tượng lịch sử
        ExportHistory history = new ExportHistory(
                null,
                userId,
                format,
                timeRange,
                mockFilePath,
                createdDate
        );

        // Lưu vào Firebase (Lưu vết lịch sử)
        FirebaseStoreManager.getInstance().addExportHistory(history, new FirebaseStoreManager.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(ExportActivity.this, "Xuất file thành công!\nĐã lưu lịch sử.", Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ExportActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}