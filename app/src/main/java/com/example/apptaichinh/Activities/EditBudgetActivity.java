package com.example.apptaichinh.Activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Budget;
import com.example.apptaichinh.model.Category;
import com.google.firebase.auth.FirebaseAuth;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EditBudgetActivity extends AppCompatActivity {

    private EditText edtLimit;
    private TextView tvStart, tvEnd;
    private Spinner spnCategory;
    private Button btnUpdate;
    private ImageView btnBack;

    private Budget oldBudget;
    private List<Category> allCategories = new ArrayList<>();
    private List<Category> filteredCategories = new ArrayList<>();
    private List<String> categoryNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_budget);

        // Nhận dữ liệu
        if (getIntent().hasExtra("budget_data")) {
            oldBudget = (Budget) getIntent().getSerializableExtra("budget_data");
        } else {
            Toast.makeText(this, "Lỗi dữ liệu", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadCategories();

        btnUpdate.setOnClickListener(v -> updateBudget());
    }

    private void initViews() {
        edtLimit = findViewById(R.id.edtLimitAmount);
        tvStart = findViewById(R.id.tvStartDate);
        tvEnd = findViewById(R.id.tvEndDate);
        spnCategory = findViewById(R.id.spnBudgetCategory);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        tvStart.setOnClickListener(v -> showDatePicker(tvStart));
        tvEnd.setOnClickListener(v -> showDatePicker(tvEnd));
    }

    private void loadCategories() {
        String userId = FirebaseAuth.getInstance().getUid();
        FirebaseStoreManager.getInstance().getCategoriesByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                allCategories.clear();
                filteredCategories.clear();
                categoryNames.clear();

                for (Category c : result) {
                    if ("Chi".equalsIgnoreCase(c.getType()) || "Chi tiêu".equalsIgnoreCase(c.getType())) {
                        filteredCategories.add(c);
                        categoryNames.add(c.getName());
                    }
                }

                adapter = new ArrayAdapter<>(EditBudgetActivity.this, android.R.layout.simple_spinner_dropdown_item, categoryNames);
                spnCategory.setAdapter(adapter);
                fillOldData();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(EditBudgetActivity.this, "Lỗi tải danh mục", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fillOldData() {
        DecimalFormat df = new DecimalFormat("#.##");
        edtLimit.setText(df.format(oldBudget.getLimitAmount()));

        // Điền ngày
        tvStart.setText(oldBudget.getStartDate());
        tvEnd.setText(oldBudget.getEndDate());

        String oldCatId = oldBudget.getCategoryId();
        for (int i = 0; i < filteredCategories.size(); i++) {
            if (filteredCategories.get(i).getCategoryId().equals(oldCatId)) {
                spnCategory.setSelection(i);
                break;
            }
        }
    }

    private void updateBudget() {
        String strLimit = edtLimit.getText().toString().trim();
        String strStart = tvStart.getText().toString();
        String strEnd = tvEnd.getText().toString();

        if (strLimit.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPos = spnCategory.getSelectedItemPosition();
        if (selectedPos < 0 || filteredCategories.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        Category selectedCat = filteredCategories.get(selectedPos);

        // Cập nhật thông tin vào object cũ (Giữ nguyên ID cũ)
        oldBudget.setLimitAmount(Double.parseDouble(strLimit));
        oldBudget.setStartDate(strStart);
        oldBudget.setEndDate(strEnd);
        oldBudget.setCategoryId(selectedCat.getCategoryId());
        oldBudget.setCategoryName(selectedCat.getName());

        // Gọi Firebase Update
        FirebaseStoreManager.getInstance().updateBudget(oldBudget, new FirebaseStoreManager.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(EditBudgetActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                finish(); // Đóng màn hình quay về Fragment
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(EditBudgetActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker(TextView tvTarget) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year);
                    tvTarget.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
}