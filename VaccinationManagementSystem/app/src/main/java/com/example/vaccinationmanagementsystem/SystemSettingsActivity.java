package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SystemSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple);
        
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvContent = findViewById(R.id.tvContent);
        
        tvTitle.setText("Cấu hình hệ thống");
        tvContent.setText("⚙️ Thiết lập cấu hình ứng dụng\n\n• Cài đặt thông báo\n• Cấu hình database\n• Thiết lập bảo mật\n• Quản lý backup");
    }
}



