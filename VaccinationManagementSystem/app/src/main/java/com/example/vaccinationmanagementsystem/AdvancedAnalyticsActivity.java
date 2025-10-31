package com.example.vaccinationmanagementsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class AdvancedAnalyticsActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    
    private TextView tvVaccinationRate;
    private TextView tvNoShowRate;
    private TextView tvStockStatus;
    private TextView tvCenterPerformance;
    private TextView tvDemographics;
    private TextView tvTrends;
    
    private Button btnRefresh;
    private Spinner spTimePeriod;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advanced_analytics);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ admin mới có thể xem analytics", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        loadAnalytics();
    }
    
    private void initViews() {
        tvVaccinationRate = findViewById(R.id.tvVaccinationRate);
        tvNoShowRate = findViewById(R.id.tvNoShowRate);
        tvStockStatus = findViewById(R.id.tvStockStatus);
        tvCenterPerformance = findViewById(R.id.tvCenterPerformance);
        tvDemographics = findViewById(R.id.tvDemographics);
        tvTrends = findViewById(R.id.tvTrends);
        
        btnRefresh = findViewById(R.id.btnRefresh);
        spTimePeriod = findViewById(R.id.spTimePeriod);
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"7 ngày qua", "30 ngày qua", "90 ngày qua", "Năm nay"});
        spTimePeriod.setAdapter(adapter);
        
        btnRefresh.setOnClickListener(v -> loadAnalytics());
    }
    
    private void loadAnalytics() {
        String timePeriod = spTimePeriod.getSelectedItem().toString();
        
        // 1. Vaccination Rate
        calculateVaccinationRate();
        
        // 2. No-show Rate
        calculateNoShowRate();
        
        // 3. Stock Status by Center
        calculateStockStatus();
        
        // 4. Center Performance
        calculateCenterPerformance();
        
        // 5. Demographics
        calculateDemographics();
        
        // 6. Trends
        calculateTrends();
        
        Toast.makeText(this, "✅ Đã cập nhật analytics cho " + timePeriod, Toast.LENGTH_SHORT).show();
    }
    
    private void calculateVaccinationRate() {
        // Mock data
        int totalPopulation = 10000000; // 10 million
        int vaccinated1Dose = 8500000;
        int vaccinated2Dose = 7200000;
        int vaccinatedBooster = 5000000;
        
        double rate1 = (vaccinated1Dose * 100.0) / totalPopulation;
        double rate2 = (vaccinated2Dose * 100.0) / totalPopulation;
        double rateBooster = (vaccinatedBooster * 100.0) / totalPopulation;
        
        String info = "📊 TỶ LỆ TIÊM CHỦNG\n\n" +
                "👥 Tổng dân số: " + formatNumber(totalPopulation) + "\n\n" +
                "💉 Đã tiêm 1 mũi: " + formatNumber(vaccinated1Dose) + " (" + String.format("%.1f%%", rate1) + ")\n" +
                "💉💉 Đã tiêm 2 mũi: " + formatNumber(vaccinated2Dose) + " (" + String.format("%.1f%%", rate2) + ")\n" +
                "💉💉💉 Đã tiêm booster: " + formatNumber(vaccinatedBooster) + " (" + String.format("%.1f%%", rateBooster) + ")\n\n" +
                getProgressBar(rate1) + " Mũi 1\n" +
                getProgressBar(rate2) + " Mũi 2\n" +
                getProgressBar(rateBooster) + " Booster";
        
        tvVaccinationRate.setText(info);
    }
    
    private void calculateNoShowRate() {
        // Mock data
        int totalAppointments = 15000;
        int completedAppointments = 13500;
        int noShowAppointments = 1200;
        int cancelledAppointments = 300;
        
        double noShowRate = (noShowAppointments * 100.0) / totalAppointments;
        double completionRate = (completedAppointments * 100.0) / totalAppointments;
        
        String info = "📅 NO-SHOW RATE\n\n" +
                "📋 Tổng lịch hẹn: " + formatNumber(totalAppointments) + "\n\n" +
                "✅ Hoàn thành: " + formatNumber(completedAppointments) + " (" + String.format("%.1f%%", completionRate) + ")\n" +
                "❌ No-show: " + formatNumber(noShowAppointments) + " (" + String.format("%.1f%%", noShowRate) + ")\n" +
                "🚫 Hủy bỏ: " + formatNumber(cancelledAppointments) + "\n\n" +
                getStatusColor(noShowRate) + " No-show rate: " + String.format("%.1f%%", noShowRate) + "\n" +
                "(Mục tiêu: < 5%)";
        
        tvNoShowRate.setText(info);
    }
    
    private void calculateStockStatus() {
        // Mock data
        Map<String, Integer> stockByCenter = new HashMap<>();
        stockByCenter.put("Trung tâm Y tế Quận 1", 1500);
        stockByCenter.put("Bệnh viện Chợ Rẫy", 3200);
        stockByCenter.put("Trung tâm Y tế Quận 5", 800);
        stockByCenter.put("Bệnh viện Nhân dân 115", 2100);
        
        StringBuilder info = new StringBuilder("📦 TỒN KHO THEO TRUNG TÂM\n\n");
        
        for (Map.Entry<String, Integer> entry : stockByCenter.entrySet()) {
            String status = entry.getValue() < 1000 ? "⚠️" : "✅";
            info.append(status).append(" ").append(entry.getKey()).append("\n");
            info.append("   Tồn kho: ").append(formatNumber(entry.getValue())).append(" liều\n\n");
        }
        
        info.append("💡 Tổng tồn kho: ").append(formatNumber(7600)).append(" liều");
        
        tvStockStatus.setText(info.toString());
    }
    
    private void calculateCenterPerformance() {
        StringBuilder info = new StringBuilder("🏥 HIỆU SUẤT TRUNG TÂM\n\n");
        
        info.append("🥇 Trung tâm tốt nhất:\n");
        info.append("   Bệnh viện Chợ Rẫy\n");
        info.append("   • Hoàn thành: 95.2%\n");
        info.append("   • No-show: 2.1%\n");
        info.append("   • Trung bình/ngày: 450 người\n\n");
        
        info.append("🥈 Trung tâm cần cải thiện:\n");
        info.append("   Trung tâm Y tế Quận 5\n");
        info.append("   • Hoàn thành: 82.5%\n");
        info.append("   • No-show: 8.7%\n");
        info.append("   • Trung bình/ngày: 120 người\n\n");
        
        info.append("📈 Khuyến nghị:\n");
        info.append("   • Tăng công suất Quận 1 (+20%)\n");
        info.append("   • Giảm no-show Quận 5 (SMS reminder)\n");
        info.append("   • Phân bổ lại tồn kho");
        
        tvCenterPerformance.setText(info.toString());
    }
    
    private void calculateDemographics() {
        StringBuilder info = new StringBuilder("👥 PHÂN TÍCH DÂN SỐ\n\n");
        
        info.append("🎂 Theo độ tuổi:\n");
        info.append("   • 0-17: 15% (1.5M người)\n");
        info.append("   • 18-49: 55% (5.5M người)\n");
        info.append("   • 50-64: 20% (2M người)\n");
        info.append("   • 65+: 10% (1M người) ⚠️ Ưu tiên\n\n");
        
        info.append("🏠 Theo khu vực:\n");
        info.append("   • Quận 1: 82% coverage\n");
        info.append("   • Quận 5: 75% coverage\n");
        info.append("   • Quận 10: 68% coverage ⚠️\n\n");
        
        info.append("⚕️ Nhóm nguy cơ cao:\n");
        info.append("   • Đã tiêm: 78%\n");
        info.append("   • Chưa tiêm: 22% (220K người) ⚠️");
        
        tvDemographics.setText(info.toString());
    }
    
    private void calculateTrends() {
        StringBuilder info = new StringBuilder("📈 XU HƯỚNG & DỰ BÁO\n\n");
        
        info.append("📊 7 ngày qua:\n");
        info.append("   • Trung bình: 2,500 người/ngày\n");
        info.append("   • Tăng: +15% so với tuần trước ↗️\n");
        info.append("   • Peak: Thứ 3, Thứ 5 (3,200 người)\n\n");
        
        info.append("🔮 Dự báo 7 ngày tới:\n");
        info.append("   • Dự kiến: 2,800 người/ngày\n");
        info.append("   • Cần chuẩn bị: 20,000 liều\n");
        info.append("   • Khuyến nghị: Tăng ca làm việc\n\n");
        
        info.append("⚠️ Cảnh báo:\n");
        info.append("   • Tồn kho Quận 5 thấp (<7 ngày)\n");
        info.append("   • 3 lô vaccine hết hạn trong 30 ngày");
        
        tvTrends.setText(info.toString());
    }
    
    private String formatNumber(int number) {
        return String.format("%,d", number).replace(",", ".");
    }
    
    private String getProgressBar(double percentage) {
        int filled = (int) (percentage / 10);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 10; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        return bar.toString();
    }
    
    private String getStatusColor(double noShowRate) {
        if (noShowRate < 5) return "✅";
        else if (noShowRate < 10) return "⚠️";
        else return "❌";
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}


