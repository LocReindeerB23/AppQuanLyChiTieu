package com.example.apptaichinh.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptaichinh.R;
import com.example.apptaichinh.model.ReportItem;

import java.text.DecimalFormat;
import java.util.List;

public class ReportItemAdapter extends RecyclerView.Adapter<ReportItemAdapter.ViewHolder> {

    private List<ReportItem> list;
    private DecimalFormat df = new DecimalFormat("#,###");

    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ReportItem item);
    }
    public ReportItemAdapter(List<ReportItem> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void updateData(List<ReportItem> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReportItem item = list.get(position);
        holder.tvName.setText(item.getName());
        holder.tvAmount.setText(df.format(item.getAmount()) + " đ");
        holder.viewColor.setBackgroundColor(item.getColor());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View viewColor;
        TextView tvName, tvAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewColor = itemView.findViewById(R.id.viewColor);
            tvName = itemView.findViewById(R.id.tvCatName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}