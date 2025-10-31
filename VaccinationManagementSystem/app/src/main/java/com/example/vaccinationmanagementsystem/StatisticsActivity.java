package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalUsers, tvTotalAppointments, tvTotalVaccinations, tvTotalCertificates;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadStatistics();
    }

    private void initViews() {
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvTotalAppointments = findViewById(R.id.tvTotalAppointments);
        tvTotalVaccinations = findViewById(R.id.tvTotalVaccinations);
        tvTotalCertificates = findViewById(R.id.tvTotalCertificates);
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadStatistics() {
        try {
            // Lấy thống kê tổng quan
            List<User> allUsers = databaseHelper.getAllUsers();
            int totalUsers = allUsers.size();
            
            // Đếm tổng số lịch hẹn (tất cả user)
            int totalAppointments = 0;
            int totalVaccinations = 0;
            int totalCertificates = 0;
            
            for (User user : allUsers) {
                List<Appointment> appointments = databaseHelper.getUserAppointments(user.getId());
                List<VaccinationRecord> vaccinations = databaseHelper.getUserVaccinationRecords(user.getId());
                List<Certificate> certificates = databaseHelper.getUserCertificates(user.getId());
                
                totalAppointments += appointments.size();
                totalVaccinations += vaccinations.size();
                totalCertificates += certificates.size();
            }
            
            // Hiển thị thống kê
            tvTotalUsers.setText("Tổng số người dùng: " + totalUsers);
            tvTotalAppointments.setText("Tổng số lịch hẹn: " + totalAppointments);
            tvTotalVaccinations.setText("Tổng số lần tiêm: " + totalVaccinations);
            tvTotalCertificates.setText("Tổng số chứng chỉ: " + totalCertificates);
            
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải thống kê: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}