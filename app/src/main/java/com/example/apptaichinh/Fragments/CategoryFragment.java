package com.example.apptaichinh.Fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.Adapter.CategoryAdapter;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Category;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class CategoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private CategoryAdapter adapter;
    private List<Category> mList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        recyclerView = view.findViewById(R.id.rvCategoryList);
        fabAdd = view.findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mList = new ArrayList<>();

        adapter = new CategoryAdapter(mList, category -> showEditDeleteDialog(category));
        recyclerView.setAdapter(adapter);
        loadData();
        fabAdd.setOnClickListener(v -> showAddDialog());

        return view;
    }

    private void loadData() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseStoreManager.getInstance().getCategoriesByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                mList.clear();
                mList.addAll(result);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                // Handle error
            }
        });
    }

    // --- HÀM THÊM MỚI ---
    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        // Inflate layout tùy chỉnh
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_category_input, null);
        builder.setView(view);

        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextInputEditText edtName = view.findViewById(R.id.edtCatName);
        RadioGroup rgType = view.findViewById(R.id.rgCatType);
        RadioButton rbChi = view.findViewById(R.id.rbChi);

        tvTitle.setText("Thêm danh mục mới");
        rbChi.setChecked(true); // Mặc định là Chi tiêu

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String name = edtName.getText().toString().trim();
            String type = (rgType.getCheckedRadioButtonId() == R.id.rbThu) ? "Thu" : "Chi";

            if (!TextUtils.isEmpty(name)) {
                String userId = FirebaseAuth.getInstance().getUid();
                Category newCat = new Category("", userId, name, type, "ic_default");

                FirebaseStoreManager.getInstance().addCategory(newCat, new FirebaseStoreManager.FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        Toast.makeText(getContext(), "Thêm thành công", Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(getContext(), "Lỗi thêm", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- HÀM CẬP NHẬT / XÓA ---
    private void showEditDeleteDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_category_input, null);
        builder.setView(view);

        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextInputEditText edtName = view.findViewById(R.id.edtCatName);
        RadioGroup rgType = view.findViewById(R.id.rgCatType);
        RadioButton rbThu = view.findViewById(R.id.rbThu);
        RadioButton rbChi = view.findViewById(R.id.rbChi);

        tvTitle.setText("Chỉnh sửa danh mục");

        edtName.setText(category.getName());
        if ("Thu".equals(category.getType())) {
            rbThu.setChecked(true);
        } else {
            rbChi.setChecked(true);
        }

        // Nút Cập nhật
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String newName = edtName.getText().toString().trim();
            String newType = (rgType.getCheckedRadioButtonId() == R.id.rbThu) ? "Thu" : "Chi";

            if (!TextUtils.isEmpty(newName)) {
                category.setName(newName);
                category.setType(newType); // Cập nhật cả loại

                FirebaseStoreManager.getInstance().updateCategory(category, new FirebaseStoreManager.FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(getContext(), "Lỗi cập nhật", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Nút Xóa
        builder.setNeutralButton("Xóa", (dialog, which) -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn chắc chắn muốn xóa?")
                    .setPositiveButton("Đồng ý", (d, w) -> {
                        FirebaseStoreManager.getInstance().deleteCategory(category.getCategoryId(), new FirebaseStoreManager.FirestoreCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                Toast.makeText(getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                                loadData();
                            }
                            @Override
                            public void onFailure(Exception e) {
                                Toast.makeText(getContext(), "Lỗi xóa", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}