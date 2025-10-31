package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private List<Appointment> appointmentList;
    private OnAppointmentClickListener listener;

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
        void onRescheduleClick(Appointment appointment);
        void onCancelClick(Appointment appointment);
    }

    public AppointmentAdapter(AppointmentActivity activity, List<Appointment> appointmentList, OnAppointmentClickListener listener) {
        this.appointmentList = appointmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        holder.bind(appointment, listener);
    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvVaccineName, tvLocation, tvDate, tvTime, tvStatus, tvTimeSlot;
        private Button btnReschedule, btnCancel, btnDetails;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTimeSlot = itemView.findViewById(R.id.tvTimeSlot);
            btnReschedule = itemView.findViewById(R.id.btnReschedule);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }

        public void bind(Appointment appointment, OnAppointmentClickListener listener) {
            tvVaccineName.setText("💉 " + appointment.getVaccineName());
            tvLocation.setText("🏥 " + appointment.getLocation());
            tvDate.setText("📅 " + appointment.getAppointmentDate());
            tvTime.setText("⏰ " + appointment.getAppointmentTime());
            tvTimeSlot.setText("🕐 " + appointment.getTimeSlot());
            
            // Set status with color
            String status = appointment.getStatus();
            tvStatus.setText("📊 " + status);
            
            // Set status color
            int statusColor;
            switch (status) {
                case "Đã đặt lịch":
                    statusColor = 0xFF2196F3; // Blue
                    break;
                case "Đã xác nhận":
                    statusColor = 0xFF4CAF50; // Green
                    break;
                case "Đã hoàn thành":
                    statusColor = 0xFF8BC34A; // Light Green
                    break;
                case "Đã hủy":
                    statusColor = 0xFFF44336; // Red
                    break;
                default:
                    statusColor = 0xFF757575; // Gray
                    break;
            }
            tvStatus.setTextColor(statusColor);

            // Set button visibility based on status
            if ("Đã hủy".equals(status) || "Đã hoàn thành".equals(status)) {
                btnReschedule.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
            } else {
                btnReschedule.setVisibility(View.VISIBLE);
                btnCancel.setVisibility(View.VISIBLE);
            }

            // Set click listeners
            btnDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });

            btnReschedule.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRescheduleClick(appointment);
                }
            });

            btnCancel.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCancelClick(appointment);
                }
            });

            // Click on item to show details
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });
        }
    }
}