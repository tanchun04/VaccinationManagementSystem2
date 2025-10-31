package com.example.vaccinationmanagementsystem;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ClinicAppointmentAdapter extends RecyclerView.Adapter<ClinicAppointmentAdapter.ViewHolder> {
    
    private List<Appointment> appointmentList;
    private OnAppointmentActionListener listener;
    
    public interface OnAppointmentActionListener {
        void onCheckIn(Appointment appointment);
        void onComplete(Appointment appointment);
        void onCancel(Appointment appointment);
        void onViewDetails(Appointment appointment);
    }
    
    public ClinicAppointmentAdapter(List<Appointment> appointmentList, OnAppointmentActionListener listener) {
        this.appointmentList = appointmentList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_clinic_appointment, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        
        holder.tvAppointmentId.setText("#" + appointment.getId());
        holder.tvDateTime.setText(appointment.getDate() + " " + appointment.getTime());
        holder.tvUserId.setText("Patient ID: " + appointment.getUserId());
        holder.tvStatus.setText(getStatusText(appointment.getStatus()));
        holder.tvStatus.setTextColor(getStatusColor(appointment.getStatus()));
        
        // Show/hide buttons based on status
        setupButtons(holder, appointment);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDetails(appointment);
            }
        });
    }
    
    private void setupButtons(ViewHolder holder, Appointment appointment) {
        String status = appointment.getStatus();
        
        // Reset visibility
        holder.btnCheckIn.setVisibility(View.GONE);
        holder.btnComplete.setVisibility(View.GONE);
        holder.btnCancel.setVisibility(View.VISIBLE);
        
        switch (status) {
            case "pending":
            case "confirmed":
                holder.btnCheckIn.setVisibility(View.VISIBLE);
                holder.btnCheckIn.setOnClickListener(v -> listener.onCheckIn(appointment));
                holder.btnCancel.setOnClickListener(v -> listener.onCancel(appointment));
                break;
                
            case "checked_in":
                holder.btnComplete.setVisibility(View.VISIBLE);
                holder.btnComplete.setOnClickListener(v -> listener.onComplete(appointment));
                holder.btnCancel.setOnClickListener(v -> listener.onCancel(appointment));
                break;
                
            case "completed":
            case "cancelled":
                holder.btnCancel.setVisibility(View.GONE);
                break;
        }
    }
    
    private String getStatusText(String status) {
        switch (status) {
            case "pending": return "⏳ Chờ xác nhận";
            case "confirmed": return "✅ Đã xác nhận";
            case "checked_in": return "🏥 Đã check-in";
            case "completed": return "✔️ Hoàn thành";
            case "cancelled": return "❌ Đã hủy";
            default: return status;
        }
    }
    
    private int getStatusColor(String status) {
        switch (status) {
            case "pending": return Color.parseColor("#FF9800"); // Orange
            case "confirmed": return Color.parseColor("#2196F3"); // Blue
            case "checked_in": return Color.parseColor("#9C27B0"); // Purple
            case "completed": return Color.parseColor("#4CAF50"); // Green
            case "cancelled": return Color.parseColor("#F44336"); // Red
            default: return Color.parseColor("#666666");
        }
    }
    
    @Override
    public int getItemCount() {
        return appointmentList != null ? appointmentList.size() : 0;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAppointmentId;
        TextView tvDateTime;
        TextView tvUserId;
        TextView tvStatus;
        Button btnCheckIn;
        Button btnComplete;
        Button btnCancel;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvAppointmentId = itemView.findViewById(R.id.tvAppointmentId);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnCheckIn = itemView.findViewById(R.id.btnCheckIn);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}


