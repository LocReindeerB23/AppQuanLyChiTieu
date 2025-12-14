package com.example.apptaichinh.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.apptaichinh.Activities.LoginActivity;
import com.example.apptaichinh.Activities.ChangePasswordActivity;
import com.example.apptaichinh.Activities.EditProfileActivity;
import com.example.apptaichinh.Activities.ExportActivity;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.User;
import com.google.firebase.auth.FirebaseAuth;

public class AccountFragment extends Fragment {

    private TextView tvName, tvEmail;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        // Ánh xạ View
        tvName = view.findViewById(R.id.tvUserName);
        tvEmail = view.findViewById(R.id.tvUserEmail);
        Button btnChangePass = view.findViewById(R.id.btnChangePassword);
        Button btnExport = view.findViewById(R.id.btnGoToExport);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        // Load dữ liệu User
        loadUserProfile();

        // Sự kiện Đổi mật khẩu
        btnChangePass.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Sự kiện Đăng xuất
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Sự kiện Xuất báo cáo
        btnExport.setOnClickListener(v -> {
             Intent intent = new Intent(getContext(), ExportActivity.class);
             startActivity(intent);
        });

        // Sự kiện Click vào tên để Sửa hồ sơ
        tvName.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(getContext(), EditProfileActivity.class);
                intent.putExtra("user_data", currentUser);
                startActivity(intent);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            tvEmail.setText(FirebaseAuth.getInstance().getCurrentUser().getEmail());
        }

        // Gọi Firestore lấy tên thật
        FirebaseStoreManager.getInstance().getUser(userId, new FirebaseStoreManager.FirestoreCallback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                if (user != null && user.getFullName() != null) {
                    tvName.setText(user.getFullName());
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Lỗi tải
            }
        });
    }
}