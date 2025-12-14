package com.example.apptaichinh.Fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.Activities.EditBudgetActivity;
import com.example.apptaichinh.Adapter.BudgetAdapter;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Budget;
import com.example.apptaichinh.model.Category;
import com.example.apptaichinh.model.Transaction;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetsFragment extends Fragment {

    private RecyclerView rvBudgetList;
    private Button btnAddBudget;
    private BudgetAdapter adapter;
    private List<Budget> mListBudget;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        rvBudgetList = view.findViewById(R.id.rvBudgetList);
        btnAddBudget = view.findViewById(R.id.btnAddBudget);

        currentUserId = FirebaseAuth.getInstance().getUid();
        mListBudget = new ArrayList<>();

        setupRecyclerView();

        btnAddBudget.setOnClickListener(v -> showAddBudgetDialog());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDataFromFirebase();
    }

    private void setupRecyclerView() {
        adapter = new BudgetAdapter(getContext(), mListBudget, new BudgetAdapter.IClickBudgetListener() {
            @Override
            public void onDeleteBudget(Budget budget) {
                // Hiển thị hộp thoại xác nhận trước khi xóa
                new AlertDialog.Builder(getContext())
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn có chắc muốn xóa ngân sách này?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            // Gọi Firebase để xóa
                            FirebaseStoreManager.getInstance().deleteBudget(budget.getBudgetId(), new FirebaseStoreManager.FirestoreCallback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    Toast.makeText(getContext(), "Đã xóa ngân sách!", Toast.LENGTH_SHORT).show();
                                    loadDataFromFirebase(); // Tải lại danh sách
                                }

                                @Override
                                public void onFailure(Exception e) {
                                    Toast.makeText(getContext(), "Lỗi xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }

            @Override
            public void onEditBudget(Budget budget) {
                Intent intent = new Intent(getContext(), EditBudgetActivity.class);
                intent.putExtra("budget_data", budget);
                startActivity(intent);
            }
        });
        rvBudgetList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvBudgetList.setAdapter(adapter);
    }

    private void loadDataFromFirebase() {
        FirebaseStoreManager.getInstance().getBudgetsByUser(currentUserId, new FirebaseStoreManager.FirestoreCallback<List<Budget>>() {
            @Override
            public void onSuccess(List<Budget> result) {
                mListBudget.clear();
                mListBudget.addAll(result);
                calculateSpentForBudgets();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Hàm tính toán chi tiêu
    private void calculateSpentForBudgets() {
        FirebaseStoreManager.getInstance().getTransactionsByUser(currentUserId, new FirebaseStoreManager.FirestoreCallback<List<Transaction>>() {
            @Override
            public void onSuccess(List<Transaction> transactions) {
                for (Budget budget : mListBudget) {
                    double totalSpent = 0;
                    for (Transaction trans : transactions) {
                        // Logic so sánh: ID trùng, Loại là Chi, Ngày trong hạn mức
                        if (trans.getCategoryId() != null
                                && budget.getCategoryId() != null
                                && trans.getCategoryId().equals(budget.getCategoryId())
                                && "Chi".equals(trans.getType())
                                && isDateInRange(trans.getDate(), budget.getStartDate(), budget.getEndDate())) {
                            totalSpent += trans.getAmount();
                        }
                    }
                    budget.setCurrentSpent(totalSpent);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) { }
        });
    }

    // Hàm kiểm tra ngày tháng
    private boolean isDateInRange(String dateCheck, String strStartDate, String strEndDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date dCheck = sdf.parse(dateCheck);
            Date dStart = sdf.parse(strStartDate);
            Date dEnd = sdf.parse(strEndDate);
            return dCheck != null && dStart != null && dEnd != null
                    && !dCheck.before(dStart) && !dCheck.after(dEnd);
        } catch (Exception e) {
            return false;
        }
    }

    private void showAddBudgetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_budget, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        Spinner spnCategory = dialogView.findViewById(R.id.spnBudgetCategory);
        EditText edtLimit = dialogView.findViewById(R.id.edtLimitAmount);
        TextView tvStart = dialogView.findViewById(R.id.tvStartDate);
        TextView tvEnd = dialogView.findViewById(R.id.tvEndDate);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        // List chứa object thật để lấy ID
        List<Category> filteredCategories = new ArrayList<>();
        // List chứa tên để hiện lên Spinner
        List<String> categoryNames = new ArrayList<>();

        FirebaseStoreManager.getInstance().getCategoriesByUser(currentUserId, new FirebaseStoreManager.FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                for (Category c : result) {
                    if ("Chi".equalsIgnoreCase(c.getType())) {
                        filteredCategories.add(c);
                        categoryNames.add(c.getName());
                    }
                }
                ArrayAdapter<String> adapterSpin = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, categoryNames);
                spnCategory.setAdapter(adapterSpin);
            }
            @Override
            public void onFailure(Exception e) {}
        });

        tvStart.setOnClickListener(v -> showDatePicker(tvStart));
        tvEnd.setOnClickListener(v -> showDatePicker(tvEnd));

        btnSave.setOnClickListener(v -> {
            String strLimit = edtLimit.getText().toString().trim();
            String strStart = tvStart.getText().toString();
            String strEnd = tvEnd.getText().toString();

            if (strLimit.isEmpty() || strStart.equals("Chọn ngày") || strEnd.equals("Chọn ngày")) {
                Toast.makeText(getContext(), "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedPos = spnCategory.getSelectedItemPosition();
            if (selectedPos < 0 || filteredCategories.isEmpty()) {
                Toast.makeText(getContext(), "Chưa chọn danh mục!", Toast.LENGTH_SHORT).show();
                return;
            }

            Category selectedCat = filteredCategories.get(selectedPos);

            Budget newBudget = new Budget(
                    null, // ID sẽ tự sinh
                    currentUserId,
                    selectedCat.getCategoryId(), // Lấy đúng ID
                    selectedCat.getName(),
                    Double.parseDouble(strLimit),
                    strStart,
                    strEnd
            );

            FirebaseStoreManager.getInstance().addBudget(newBudget, new FirebaseStoreManager.FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(getContext(), "Thêm ngân sách thành công!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadDataFromFirebase();
                }
                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(getContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDatePicker(TextView tvTarget) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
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