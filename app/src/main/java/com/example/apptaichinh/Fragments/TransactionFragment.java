package com.example.apptaichinh.Fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.Activities.AddTransactionActivity;
import com.example.apptaichinh.Activities.EditTransactionActivity;
import com.example.apptaichinh.Adapter.TransactionAdapter;
import com.example.apptaichinh.R;
import com.example.apptaichinh.firebase.FirebaseStoreManager;
import com.example.apptaichinh.model.Transaction;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class TransactionFragment extends Fragment {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> mList;
    private TextView tvTotalBalance;
    private FloatingActionButton fabAdd;
    private DecimalFormat formatter = new DecimalFormat("#,###");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaction, container, false);

        recyclerView = view.findViewById(R.id.rvTransactionList);
        tvTotalBalance = view.findViewById(R.id.txtTotalBalance);
        fabAdd = view.findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mList = new ArrayList<>();
        adapter = new TransactionAdapter(mList, new TransactionAdapter.OnTransactionListener() {
            @Override
            public void onItemLongClick(Transaction transaction) {
                showOptionsDialog(transaction);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddTransactionActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDataFromFirebase();
    }

    private void loadDataFromFirebase() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseStoreManager.getInstance().getTransactionsByUser(userId, new FirebaseStoreManager.FirestoreCallback<List<Transaction>>() {
            @Override
            public void onSuccess(List<Transaction> result) {
                mList.clear();
                mList.addAll(result);
                adapter.notifyDataSetChanged();
                calculateTotalBalance();
            }

            @Override
            public void onFailure(Exception e) {
                // Xử lý lỗi nếu cần
            }
        });
    }

    // --- HÀM HIỂN THỊ MENU LỰA CHỌN ---
    private void showOptionsDialog(Transaction transaction) {
        String[] options = {"Sửa giao dịch", "Xóa giao dịch"};

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Chọn thao tác");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                Intent intent = new Intent(getActivity(), EditTransactionActivity.class);
                intent.putExtra("transaction_data", transaction);
                startActivity(intent);
            } else if (which == 1) {
                confirmDelete(transaction);
            }
        });
        builder.show();
    }

    private void confirmDelete(Transaction transaction) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa giao dịch này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    FirebaseStoreManager.getInstance().deleteTransaction(transaction.getTransactionId(), new FirebaseStoreManager.FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Toast.makeText(getContext(), "Đã xóa thành công", Toast.LENGTH_SHORT).show();
                            loadDataFromFirebase();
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

    private void calculateTotalBalance() {
        double total = 0;
        for (Transaction t : mList) {
            if ("Thu".equals(t.getType())) {
                total += t.getAmount();
            } else {
                total -= t.getAmount();
            }
        }
        tvTotalBalance.setText(formatter.format(total) + " đ");
    }
}