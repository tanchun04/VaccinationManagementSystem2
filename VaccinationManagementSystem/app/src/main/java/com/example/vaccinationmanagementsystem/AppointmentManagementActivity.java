package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AppointmentManagementActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple);
        
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvContent = findViewById(R.id.tvContent);
        
        tvTitle.setText("Quản lý lịch hẹn");
        tvContent.setText("📅 Quản lý tất cả lịch hẹn trong hệ thống\n\n• Xem danh sách lịch hẹn\n• Cập nhật trạng thái\n• Hủy lịch hẹn\n• Thống kê lịch hẹn");
    }
}



