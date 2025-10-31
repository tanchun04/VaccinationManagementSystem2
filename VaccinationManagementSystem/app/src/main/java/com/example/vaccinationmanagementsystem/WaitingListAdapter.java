package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class WaitingListAdapter extends RecyclerView.Adapter<WaitingListAdapter.ViewHolder> {
    
    private List<WaitingList> waitingEntries;
    private DatabaseHelper databaseHelper;
    private OnWaitingListClickListener clickListener;
    
    public interface OnWaitingListClickListener {
        void onWaitingListClick(WaitingList entry);
    }
    
    public WaitingListAdapter(List<WaitingList> waitingEntries, DatabaseHelper dbHelper, OnWaitingListClickListener listener) {
        this.waitingEntries = waitingEntries;
        this.databaseHelper = dbHelper;
        this.clickListener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waiting_list, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaitingList entry = waitingEntries.get(position);
        
        // Get user information
        User user = databaseHelper.getUserById(entry.getUserId());
        String userName = user != null ? user.getFullName() : "User #" + entry.getUserId();
        
        holder.tvUserName.setText(userName);
        holder.tvVaccineName.setText(entry.getVaccineType());
        holder.tvPriority.setText("Độ ưu tiên: " + entry.getPriorityScore());
        holder.tvAddedDate.setText("Ngày đăng ký: " + entry.getAddedAt());
        holder.tvStatus.setText(entry.getStatus());
        
        // Color code status
        if ("pending".equals(entry.getStatus())) {
            holder.tvStatus.setTextColor(0xFFFF9800); // Orange
        } else if ("contacted".equals(entry.getStatus())) {
            holder.tvStatus.setTextColor(0xFF2196F3); // Blue
        } else if ("scheduled".equals(entry.getStatus())) {
            holder.tvStatus.setTextColor(0xFF4CAF50); // Green
        } else {
            holder.tvStatus.setTextColor(0xFF666666); // Gray
        }
        
        // Priority badge
        if (entry.getPriorityScore() >= 8) {
            holder.tvPriorityBadge.setVisibility(View.VISIBLE);
            holder.tvPriorityBadge.setText("⚠️ CAO");
            holder.tvPriorityBadge.setTextColor(0xFFF44336);
        } else if (entry.getPriorityScore() >= 5) {
            holder.tvPriorityBadge.setVisibility(View.VISIBLE);
            holder.tvPriorityBadge.setText("TRUNG BÌNH");
            holder.tvPriorityBadge.setTextColor(0xFFFF9800);
        } else {
            holder.tvPriorityBadge.setVisibility(View.GONE);
        }
        
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onWaitingListClick(entry);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return waitingEntries.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvVaccineName, tvPriority, tvAddedDate, tvStatus, tvPriorityBadge;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvAddedDate = itemView.findViewById(R.id.tvAddedDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
        }
    }
}

