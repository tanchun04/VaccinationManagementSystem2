package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.ViewHolder> {
    
    private List<TimeSlot> timeSlots;
    private OnTimeSlotClickListener clickListener;
    
    public interface OnTimeSlotClickListener {
        void onTimeSlotClick(TimeSlot timeSlot);
    }
    
    public TimeSlotAdapter(List<TimeSlot> timeSlots, OnTimeSlotClickListener listener) {
        this.timeSlots = timeSlots;
        this.clickListener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_time_slot, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimeSlot slot = timeSlots.get(position);
        
        holder.tvDate.setText(slot.getDate());
        holder.tvTimeSlot.setText(slot.getTimeSlot());
        holder.tvCapacity.setText("Sức chứa: " + slot.getCapacity());
        holder.tvBooked.setText("Đã đặt: " + slot.getBookedCount());
        
        int available = slot.getCapacity() - slot.getBookedCount();
        holder.tvAvailable.setText("Còn trống: " + available);
        
        // Color coding based on availability
        if (available == 0) {
            holder.tvAvailable.setTextColor(0xFFF44336); // Red
        } else if (available < 5) {
            holder.tvAvailable.setTextColor(0xFFFF9800); // Orange
        } else {
            holder.tvAvailable.setTextColor(0xFF4CAF50); // Green
        }
        
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTimeSlotClick(slot);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return timeSlots.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTimeSlot, tvCapacity, tvBooked, tvAvailable;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTimeSlot = itemView.findViewById(R.id.tvTimeSlot);
            tvCapacity = itemView.findViewById(R.id.tvCapacity);
            tvBooked = itemView.findViewById(R.id.tvBooked);
            tvAvailable = itemView.findViewById(R.id.tvAvailable);
        }
    }
}


