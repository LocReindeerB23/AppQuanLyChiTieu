package com.example.apptaichinh.Adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.R;
import com.example.apptaichinh.model.Transaction;

import java.text.DecimalFormat;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private OnTransactionListener listener;

    public interface OnTransactionListener {
        void onItemLongClick(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactionList, OnTransactionListener listener) {
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.tvCategory.setText(transaction.getCategoryName());
        holder.tvNote.setText(transaction.getNote());
        holder.tvDate.setText(transaction.getDate());

        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedAmount = formatter.format(transaction.getAmount()) + " đ";
        holder.tvAmount.setText(formattedAmount);

        if ("Thu".equals(transaction.getType())) {
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Xanh
        } else {
            holder.tvAmount.setTextColor(Color.parseColor("#F44336")); // Đỏ
        }

        // --- Bắt sự kiện nhấn giữ (Long Click) ---
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(transaction);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvNote, tvAmount, tvDate;
        ImageView imgIcon;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategoryName);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);
            imgIcon = itemView.findViewById(R.id.imgIcon);
        }
    }
}