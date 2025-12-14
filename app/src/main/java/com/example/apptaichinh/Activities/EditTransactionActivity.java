package com.example.apptaichinh.Activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Category;
import com.example.apptaichinh.model.Transaction;
import com.google.firebase.auth.FirebaseAuth;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EditTransactionActivity extends AppCompatActivity {

    private EditText edtAmount, edtNote;
    private TextView tvDate;
    private Spinner spnCategory;
    private RadioGroup rgType;
    private RadioButton rbIncome, rbExpense;
    private Button btnUpdate;
    private ImageView btnBack;

    private Calendar myCalendar = Calendar.getInstance();
    private List<Category> allCategories = new ArrayList<>();
    private List<String> spinnerList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private Transaction oldTransaction; // Biến lưu giao dịch cũ
    private List<Category> filteredCategories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaction); // Gọi layout mới

        // Nhận dữ liệu từ màn hình danh sách gửi sang
        if (getIntent().hasExtra("transaction_data")) {
            oldTransaction = (Transaction) getIntent().getSerializableExtra("transaction_data");
        } else {
            Toast.makeText(this, "Không tìm thấy dữ liệu", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupSpinner();
        setupDatePicker();
        loadCategoriesFromFirebase();
        btnUpdate.setOnClickListener(v -> updateTransaction());
    }

    private void initViews() {
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        tvDate = findViewById(R.id.tvDateSelect);
        spnCategory = findViewById(R.id.spnCategory);
        rgType = findViewById(R.id.rgType);
        rbIncome = findViewById(R.id.rbIncome);
        rbExpense = findViewById(R.id.rbExpense);
        btnUpdate = findViewById(R.id.btnUpdate);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rgType.setOnCheckedChangeListener((group, checkedId) -> filterCategories());
    }

    private void setupSpinner() {
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(adapter);
    }

    private void loadCategoriesFromFirebase() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseStoreManager.getInstance().getCategoriesByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                allCategories.clear();
                allCategories.addAll(result);
                fillOldData();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(EditTransactionActivity.this, "Lỗi tải danh mục", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- HÀM ĐIỀN DỮ LIỆU CŨ VÀO FORM ---
    private void fillOldData() {
        // Số tiền
        DecimalFormat df = new DecimalFormat("#.##");
        edtAmount.setText(df.format(oldTransaction.getAmount()));

        // Ghi chú
        edtNote.setText(oldTransaction.getNote());

        // Ngày
        tvDate.setText(oldTransaction.getDate());
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            myCalendar.setTime(sdf.parse(oldTransaction.getDate()));
        } catch (Exception e) {}

        // Loại Thu/Chi
        if ("Thu".equals(oldTransaction.getType())) {
            rbIncome.setChecked(true);
        } else {
            rbExpense.setChecked(true);
        }

        // Danh mục
        filterCategories();
        String oldCatName = oldTransaction.getCategoryName();
        int index = spinnerList.indexOf(oldCatName);
        if (index >= 0) {
            spnCategory.setSelection(index);
        }
    }

    private void filterCategories() {
        spinnerList.clear();
        filteredCategories.clear(); // Xóa list phụ
        String currentType = rbIncome.isChecked() ? "Thu" : "Chi";

        for (Category cat : allCategories) {
            if (cat.getType().equalsIgnoreCase(currentType)) {
                spinnerList.add(cat.getName());
                filteredCategories.add(cat);
            }
        }
        if (spinnerList.isEmpty()) spinnerList.add("Chưa có danh mục");
        adapter.notifyDataSetChanged();
        if (oldTransaction != null) {
            for (int i = 0; i < filteredCategories.size(); i++) {
                // So sánh bằng ID sẽ chính xác hơn so sánh bằng Tên
                if (filteredCategories.get(i).getCategoryId().equals(oldTransaction.getCategoryId())) {
                    spnCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener date = (view, year, month, day) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, day);

            String myFormat = "dd/MM/yyyy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
            tvDate.setText(sdf.format(myCalendar.getTime()));
        };
        tvDate.setOnClickListener(v -> new DatePickerDialog(EditTransactionActivity.this, date,
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void updateTransaction() {
        String amountStr = edtAmount.getText().toString();
        String note = edtNote.getText().toString();
        String date = tvDate.getText().toString();

        // Kiểm tra danh mục
        if (spinnerList.isEmpty() || spnCategory.getSelectedItem().toString().equals("Chưa có danh mục")) {
            Toast.makeText(this, "Danh mục không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        // LẤY CATEGORY ID TỪ LIST PHỤ
        int position = spnCategory.getSelectedItemPosition();
        if (position >= 0 && position < filteredCategories.size()) {
            Category selectedCat = filteredCategories.get(position);

            // Cập nhật thông tin vào object cũ
            oldTransaction.setAmount(Double.parseDouble(amountStr));
            oldTransaction.setNote(note);
            oldTransaction.setDate(date);
            oldTransaction.setCategoryId(selectedCat.getCategoryId());
            oldTransaction.setCategoryName(selectedCat.getName());
            oldTransaction.setType(rbIncome.isChecked() ? "Thu" : "Chi");

            // Gọi Firebase cập nhật
            FirebaseStoreManager.getInstance().updateTransaction(oldTransaction, new FirebaseStoreManager.FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(EditTransactionActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(EditTransactionActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Lỗi chọn danh mục", Toast.LENGTH_SHORT).show();
        }
    }
}