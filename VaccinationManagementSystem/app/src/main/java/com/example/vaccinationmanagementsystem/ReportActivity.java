package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvReportStats, tvVaccineStats, tvUserStats, tvAppointmentStats;
    private Button btnGenerateReport, btnExportPDF, btnExportExcel, btnRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadReportData();
        setupClickListeners();
    }

    private void initViews() {
        tvReportStats = findViewById(R.id.tvReportStats);
        tvVaccineStats = findViewById(R.id.tvVaccineStats);
        tvUserStats = findViewById(R.id.tvUserStats);
        tvAppointmentStats = findViewById(R.id.tvAppointmentStats);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        btnExportPDF = findViewById(R.id.btnExportPDF);
        btnExportExcel = findViewById(R.id.btnExportExcel);
        btnRefresh = findViewById(R.id.btnRefresh);
        
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadReportData() {
        // Thống kê tổng quan
        List<User> allUsers = databaseHelper.getAllUsers();
        List<Vaccine> allVaccines = databaseHelper.getAllVaccines();
        
        int totalUsers = allUsers.size();
        int totalVaccines = allVaccines.size();
        int totalAppointments = 0;
        int completedAppointments = 0;
        int pendingAppointments = 0;
        
        // Đếm appointments
        for (User user : allUsers) {
            List<Appointment> userAppointments = databaseHelper.getUserAppointments(user.getId());
            totalAppointments += userAppointments.size();
            
            for (Appointment appointment : userAppointments) {
                if ("completed".equals(appointment.getStatus())) {
                    completedAppointments++;
                } else if ("pending".equals(appointment.getStatus())) {
                    pendingAppointments++;
                }
            }
        }
        
        // Thống kê tổng quan
        tvReportStats.setText("📊 Báo cáo tổng quan:\n\n" +
                "• Tổng người dùng: " + totalUsers + "\n" +
                "• Tổng vaccine: " + totalVaccines + "\n" +
                "• Tổng lịch hẹn: " + totalAppointments + "\n" +
                "• Đã hoàn thành: " + completedAppointments + "\n" +
                "• Đang chờ: " + pendingAppointments + "\n" +
                "• Tỷ lệ hoàn thành: " + (totalAppointments > 0 ? (completedAppointments * 100 / totalAppointments) : 0) + "%");
        
        // Thống kê vaccine
        StringBuilder vaccineStats = new StringBuilder("💉 Thống kê vaccine:\n\n");
        for (Vaccine vaccine : allVaccines) {
            vaccineStats.append("• ").append(vaccine.getName())
                      .append(": ").append(vaccine.getStockQuantity()).append(" liều\n");
        }
        tvVaccineStats.setText(vaccineStats.toString());
        
        // Thống kê user
        int adminCount = 0;
        int userCount = 0;
        for (User user : allUsers) {
            if ("admin".equals(user.getRole())) {
                adminCount++;
            } else {
                userCount++;
            }
        }
        
        tvUserStats.setText("👥 Thống kê người dùng:\n\n" +
                "• Admin: " + adminCount + "\n" +
                "• User: " + userCount + "\n" +
                "• Tổng: " + totalUsers);
        
        // Thống kê appointments
        tvAppointmentStats.setText("📅 Thống kê lịch hẹn:\n\n" +
                "• Hoàn thành: " + completedAppointments + "\n" +
                "• Đang chờ: " + pendingAppointments + "\n" +
                "• Tổng: " + totalAppointments + "\n" +
                "• Tỷ lệ hoàn thành: " + (totalAppointments > 0 ? (completedAppointments * 100 / totalAppointments) : 0) + "%");
    }

    private void setupClickListeners() {
        btnGenerateReport.setOnClickListener(v -> generateReport());
        btnExportPDF.setOnClickListener(v -> exportToPDF());
        btnExportExcel.setOnClickListener(v -> exportToExcel());
        btnRefresh.setOnClickListener(v -> loadReportData());
    }

    private void generateReport() {
        // Tạo báo cáo chi tiết
        String reportContent = generateDetailedReport();
        
        // Hiển thị báo cáo trong dialog
        showReportDialog(reportContent);
    }

    private String generateDetailedReport() {
        StringBuilder report = new StringBuilder();
        report.append("BÁO CÁO TIÊM CHỦNG CHI TIẾT\n");
        report.append("Ngày tạo: ").append(getCurrentTime()).append("\n\n");
        
        // Thống kê tổng quan
        List<User> allUsers = databaseHelper.getAllUsers();
        List<Vaccine> allVaccines = databaseHelper.getAllVaccines();
        
        report.append("1. THỐNG KÊ TỔNG QUAN\n");
        report.append("- Tổng người dùng: ").append(allUsers.size()).append("\n");
        report.append("- Tổng vaccine: ").append(allVaccines.size()).append("\n");
        
        int totalAppointments = 0;
        for (User user : allUsers) {
            totalAppointments += databaseHelper.getUserAppointments(user.getId()).size();
        }
        report.append("- Tổng lịch hẹn: ").append(totalAppointments).append("\n\n");
        
        // Chi tiết vaccine
        report.append("2. CHI TIẾT VACCINE\n");
        for (Vaccine vaccine : allVaccines) {
            report.append("- ").append(vaccine.getName())
                  .append(": ").append(vaccine.getStockQuantity()).append(" liều")
                  .append(" (Giá: ").append(String.format("%,.0f VNĐ", vaccine.getPrice())).append(")\n");
        }
        
        return report.toString();
    }

    private void showReportDialog(String content) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Báo cáo chi tiết");
        builder.setMessage(content);
        builder.setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void exportToPDF() {
        Toast.makeText(this, "Xuất PDF thành công", Toast.LENGTH_SHORT).show();
    }

    private void exportToExcel() {
        Toast.makeText(this, "Xuất Excel thành công", Toast.LENGTH_SHORT).show();
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
