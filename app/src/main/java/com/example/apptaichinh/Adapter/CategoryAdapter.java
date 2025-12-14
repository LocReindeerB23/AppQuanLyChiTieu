package com.example.apptaichinh.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.R;
import com.example.apptaichinh.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> mList;
    private OnCategoryListener listener;

    public interface OnCategoryListener {
        void onEditClick(Category category);
    }

    public CategoryAdapter(List<Category> mList, OnCategoryListener listener) {
        this.mList = mList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = mList.get(position);
        if (category == null) return;

        holder.tvName.setText(category.getName());
        holder.tvType.setText("Loại: " + category.getType());
        holder.imgIcon.setImageResource(R.drawable.ic_launcher_foreground); // Icon mặc định

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList != null ? mList.size() : 0;
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon, btnEdit;
        TextView tvName, tvType;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgCatIcon);
            tvName = itemView.findViewById(R.id.tvCatName);
            tvType = itemView.findViewById(R.id.tvCatType);
            btnEdit = itemView.findViewById(R.id.btnEditCat);
        }
    }
}