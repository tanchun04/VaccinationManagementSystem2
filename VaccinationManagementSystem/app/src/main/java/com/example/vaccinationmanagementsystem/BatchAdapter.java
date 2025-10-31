package com.example.vaccinationmanagementsystem;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BatchAdapter extends RecyclerView.Adapter<BatchAdapter.ViewHolder> {
    
    private List<VaccineBatch> batchList;
    private OnBatchClickListener listener;
    
    public interface OnBatchClickListener {
        void onBatchClick(VaccineBatch batch);
    }
    
    public BatchAdapter(List<VaccineBatch> batchList, OnBatchClickListener listener) {
        this.batchList = batchList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VaccineBatch batch = batchList.get(position);
        
        String statusIcon = "✅";
        int daysLeft = batch.getDaysUntilExpiry();
        if (daysLeft < 7) {
            statusIcon = "🔴";
            holder.tvName.setTextColor(Color.RED);
        } else if (daysLeft < 30) {
            statusIcon = "⚠️";
            holder.tvName.setTextColor(Color.parseColor("#FF9800"));
        } else {
            holder.tvName.setTextColor(Color.BLACK);
        }
        
        holder.tvName.setText(statusIcon + " " + batch.getVaccineName() + " - " + batch.getBatchNumber());
        holder.tvDetails.setText(
            "📦 Tồn: " + batch.getAvailableQuantity() + "/" + batch.getQuantity() + " liều\n" +
            "✅ Đã dùng: " + batch.getUsedQuantity() + " | ❌ Lãng phí: " + batch.getWastedQuantity() + "\n" +
            "📅 Nhận: " + batch.getReceivedDate() + " | HSD: " + batch.getExpiryDate() + " (" + daysLeft + " ngày)\n" +
            "🏥 " + (batch.getCenterName() != null ? batch.getCenterName() : "Chưa phân bổ")
        );
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBatchClick(batch);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return batchList.size();
    }
    
    public void updateData(List<VaccineBatch> newList) {
        this.batchList = newList;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
            tvDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}




