package com.example.apptaichinh.Adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.R;
import com.example.apptaichinh.model.Budget;

import java.text.DecimalFormat;
import java.util.List;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private Context context;
    private List<Budget> budgetList;
    private IClickBudgetListener listener;

    public interface IClickBudgetListener {
        void onEditBudget(Budget budget);
        void onDeleteBudget(Budget budget);
    }

    public BudgetAdapter(Context context, List<Budget> budgetList, IClickBudgetListener listener) {
        this.context = context;
        this.budgetList = budgetList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        Budget budget = budgetList.get(position);
        if (budget == null) return;

        //Hiển thị tên danh mục
        holder.tvCategoryName.setText(budget.getCategoryName());

        // Format tiền tệ (Ví dụ: 1.000.000đ)
        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.tvLimit.setText(formatter.format(budget.getLimitAmount()) + "đ");

        // Số tiền đã chi
        holder.tvSpent.setText(formatter.format(budget.getCurrentSpent()) + "đ");

        // Xử lý Progress Bar
        int progress = budget.getProgressPercentage();
        holder.progressBar.setProgress(progress);
        holder.tvPercent.setText(progress + "%");

        // Đổi màu thanh progress bar tùy theo mức độ chi tiêu
        if (progress >= 100) {
            // Vượt quá ngân sách -> Màu đỏ
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.RED));
            holder.tvPercent.setTextColor(Color.RED);
        } else if (progress >= 80) {
            // Gần hết ngân sách -> Màu cam
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
            holder.tvPercent.setTextColor(Color.parseColor("#FF9800"));
        } else {
            // An toàn -> Màu xanh
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            holder.tvPercent.setTextColor(Color.parseColor("#4CAF50"));
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditBudget(budget));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteBudget(budget));
    }

    @Override
    public int getItemCount() {
        return budgetList != null ? budgetList.size() : 0;
    }

    public static class BudgetViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvPercent, tvSpent, tvLimit;
        ProgressBar progressBar;
        ImageView btnEdit, btnDelete;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvPercent = itemView.findViewById(R.id.tvPercent);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            progressBar = itemView.findViewById(R.id.progressBar);

            // Ánh xạ View
            btnEdit = itemView.findViewById(R.id.btnEditBudget);
            btnDelete = itemView.findViewById(R.id.btnDeleteBudget);
        }
    }
}