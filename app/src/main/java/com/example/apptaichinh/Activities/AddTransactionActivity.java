package com.example.apptaichinh.Activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    // Khai báo các view
    private EditText edtAmount, edtNote;
    private TextView tvDate;
    private Spinner spnCategory;
    private RadioGroup rgType;
    private RadioButton rbIncome, rbExpense;
    private Button btnSave;
    private ImageView btnBack;

    // Biến xử lý ngày tháng
    private Calendar myCalendar = Calendar.getInstance();

    // Biến xử lý danh sách danh mục
    private List<Category> allCategories = new ArrayList<>(); // Chứa tất cả danh mục tải về
    private List<String> spinnerList = new ArrayList<>();     // Chứa tên danh mục để hiện lên Spinner
    private List<Category> filteredCategories = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        initViews();
        setupSpinner();
        setupDatePicker();

        // Gọi hàm tải danh mục từ Firebase ngay khi mở màn hình
        loadCategoriesFromFirebase();

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void initViews() {
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        tvDate = findViewById(R.id.tvDateSelect);
        spnCategory = findViewById(R.id.spnCategory);

        rgType = findViewById(R.id.rgType);
        rbIncome = findViewById(R.id.rbIncome);
        rbExpense = findViewById(R.id.rbExpense);

        btnSave = findViewById(R.id.btnSaveTransaction);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        updateLabel(); // Hiển thị ngày hôm nay

        // --- Lắng nghe sự kiện đổi Thu/Chi để lọc lại Spinner ---
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            filterCategories();
        });
    }

    private void setupSpinner() {
        // Khởi tạo Adapter rỗng ban đầu
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(adapter);
    }

    // --- HÀM TẢI DANH MỤC TỪ FIREBASE ---
    private void loadCategoriesFromFirebase() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseStoreManager.getInstance().getCategoriesByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                allCategories.clear();
                allCategories.addAll(result);

                filterCategories();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddTransactionActivity.this, "Lỗi tải danh mục: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- HÀM LỌC DANH MỤC THEO THU/CHI ---
    private void filterCategories() {
        spinnerList.clear();
        filteredCategories.clear();

        // Xác định đang chọn Thu hay Chi
        String currentType = rbIncome.isChecked() ? "Thu" : "Chi";

        // Duyệt qua list tổng, chỉ lấy cái nào trùng loại
        for (Category cat : allCategories) {
            // So sánh chuỗi (Thu với Thu, Chi với Chi)
            if (cat.getType().equalsIgnoreCase(currentType)) {
                spinnerList.add(cat.getName());
                filteredCategories.add(cat);
            }
        }

        // Nếu không có danh mục nào thuộc loại này
        if (spinnerList.isEmpty()) {
            spinnerList.add("Chưa có danh mục");
        }

        // Cập nhật giao diện
        adapter.notifyDataSetChanged();
        spnCategory.setSelection(0);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener date = (view, year, month, day) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, day);
            updateLabel();
        };

        tvDate.setOnClickListener(v -> new DatePickerDialog(AddTransactionActivity.this, date,
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        tvDate.setText(sdf.format(myCalendar.getTime()));
    }

    private void saveTransaction() {
        String amountStr = edtAmount.getText().toString();
        String note = edtNote.getText().toString();
        String date = tvDate.getText().toString();

        // 1. Kiểm tra số tiền
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Kiểm tra danh mục
        // Lấy vị trí item đang chọn trên Spinner
        int position = spnCategory.getSelectedItemPosition();

        // Kiểm tra danh sách filteredCategories có dữ liệu không
        if (filteredCategories.isEmpty() || position < 0 || position >= filteredCategories.size()) {
            Toast.makeText(this, "Vui lòng chọn danh mục hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra trường hợp item hiển thị là "Chưa có danh mục"
        String selectedName = spnCategory.getSelectedItem().toString();
        if (selectedName.equals("Chưa có danh mục")) {
            Toast.makeText(this, "Vui lòng tạo danh mục trước!", Toast.LENGTH_SHORT).show();
            return;
        }

        // LẤY ĐỐI TƯỢNG CATEGORY ĐƯỢC CHỌN
        Category selectedCat = filteredCategories.get(position);
        String selectedCategoryId = selectedCat.getCategoryId(); // Lấy ID chuẩn
        String selectedCategoryName = selectedCat.getName();     // Lấy Tên chuẩn

        double amount = Double.parseDouble(amountStr);
        String userId = FirebaseAuth.getInstance().getUid();
        String type = rbIncome.isChecked() ? "Thu" : "Chi";

        if (userId == null) return;

        // TẠO TRANSACTION VỚI CONSTRUCTOR MỚI
        Transaction transaction = new Transaction(
                "",                   // transactionId (Firebase tự tạo sau)
                userId,
                type,
                amount,
                selectedCategoryId,   // <--- ID DANH MỤC
                selectedCategoryName, // <--- TÊN DANH MỤC
                note,
                date
        );

        // Lưu lên Firebase
        FirebaseStoreManager.getInstance().addTransaction(transaction, new FirebaseStoreManager.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(AddTransactionActivity.this, "Thêm thành công!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddTransactionActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}