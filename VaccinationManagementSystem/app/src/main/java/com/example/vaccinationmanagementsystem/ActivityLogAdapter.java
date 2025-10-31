package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ActivityLogAdapter extends RecyclerView.Adapter<ActivityLogAdapter.LogViewHolder> {

    private List<ActivityLogActivity.ActivityLog> logList;
    private ActivityLogActivity activity;

    public ActivityLogAdapter(List<ActivityLogActivity.ActivityLog> logList, ActivityLogActivity activity) {
        this.logList = logList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        ActivityLogActivity.ActivityLog log = logList.get(position);
        holder.bind(log);
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public static class LogViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUsername, tvDescription, tvAction, tvTimestamp;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAction = itemView.findViewById(R.id.tvAction);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }

        public void bind(ActivityLogActivity.ActivityLog log) {
            tvUsername.setText("👤 " + log.getUsername());
            tvDescription.setText(log.getDescription());
            tvAction.setText(getActionText(log.getAction()));
            tvTimestamp.setText("🕒 " + log.getTimestamp());
        }

        private String getActionText(String action) {
            switch (action) {
                case "LOGIN":
                    return "🔐 Đăng nhập";
                case "VACCINE_ADD":
                    return "💉 Thêm vaccine";
                case "VACCINE_UPDATE":
                    return "📝 Cập nhật vaccine";
                case "BACKUP":
                    return "💾 Backup";
                case "REGISTER":
                    return "👤 Đăng ký";
                case "APPOINTMENT_CREATE":
                    return "📅 Tạo lịch hẹn";
                case "REPORT_VIEW":
                    return "📊 Xem báo cáo";
                case "USER_UPDATE":
                    return "✏️ Cập nhật user";
                default:
                    return "⚙️ " + action;
            }
        }
    }
}



