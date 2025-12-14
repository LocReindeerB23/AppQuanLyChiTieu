package com.example.apptaichinh.Activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.User;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtEmail;
    private Button btnSave;
    private ImageView btnBack;

    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        if (getIntent().hasExtra("user_data")) {
            currentUser = (User) getIntent().getSerializableExtra("user_data");
        } else {
            Toast.makeText(this, "Không tìm thấy dữ liệu người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        fillData();

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void initViews() {
        edtName = findViewById(R.id.edtFullName);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btnBack);
    }

    private void fillData() {
        if (currentUser != null) {
            edtName.setText(currentUser.getFullName());
            edtEmail.setText(currentUser.getEmail());
            if (currentUser.getPhoneNumber() != null) {
                edtPhone.setText(currentUser.getPhoneNumber());
            }
        }
    }

    private void saveProfile() {
        String newName = edtName.getText().toString().trim();
        String newPhone = edtPhone.getText().toString().trim();

        if (newName.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cập nhật vào object User
        currentUser.setFullName(newName);
        currentUser.setPhoneNumber(newPhone);

        // Gọi Firebase để lưu
        FirebaseStoreManager.getInstance().updateUser(currentUser, new FirebaseStoreManager.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(EditProfileActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                finish(); // Quay về màn hình trước
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(EditProfileActivity.this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}