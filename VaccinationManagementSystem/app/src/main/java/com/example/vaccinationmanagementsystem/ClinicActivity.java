package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.card.MaterialCardView;

public class ClinicActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvWelcome, tvClinicName, tvTodayAppointments, tvPendingCheckIns, tvVaccinesAvailable;
    private int centerId = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        // Verify clinic role
        if (!sessionManager.isClinic()) {
            Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initializeViews();
        loadClinicData();
        setupFeatureCards();
    }
    
    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvClinicName = findViewById(R.id.tvClinicName);
        tvTodayAppointments = findViewById(R.id.tvTodayAppointments);
        tvPendingCheckIns = findViewById(R.id.tvPendingCheckIns);
        tvVaccinesAvailable = findViewById(R.id.tvVaccinesAvailable);
        
        String username = sessionManager.getUsername();
        tvWelcome.setText("Xin chào, " + username);
    }
    
    private void loadClinicData() {
        try {
            // Get clinic info
            User currentUser = sessionManager.getCurrentUser();
            tvClinicName.setText(currentUser.getFullName());
            
            // Get today's date
            String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
            
            // Load today's appointments
            java.util.List<Appointment> todayAppointments = databaseHelper.getAppointmentsByDate(today);
            int totalToday = todayAppointments != null ? todayAppointments.size() : 0;
            tvTodayAppointments.setText(String.valueOf(totalToday));
            
            // Count pending check-ins (confirmed but not checked in)
            int pendingCheckIns = 0;
            if (todayAppointments != null) {
                for (Appointment apt : todayAppointments) {
                    if ("confirmed".equals(apt.getStatus()) || "pending".equals(apt.getStatus())) {
                        pendingCheckIns++;
                    }
                }
            }
            tvPendingCheckIns.setText(String.valueOf(pendingCheckIns));
            
            // Get available vaccines count
            java.util.List<VaccineBatch> batches = databaseHelper.getAllBatches();
            int availableVaccines = 0;
            if (batches != null) {
                for (VaccineBatch batch : batches) {
                    availableVaccines += (batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity());
                }
            }
            tvVaccinesAvailable.setText(String.valueOf(availableVaccines));
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void setupFeatureCards() {
        // QR Check-in
        MaterialCardView cardQRCheckIn = findViewById(R.id.cardQRCheckIn);
        cardQRCheckIn.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, QRCheckInActivity.class);
            startActivity(intent);
        });
        
        // View Appointments
        MaterialCardView cardAppointments = findViewById(R.id.cardAppointments);
        cardAppointments.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicAppointmentsActivity.class);
            startActivity(intent);
        });
        
        // Vaccine Inventory
        MaterialCardView cardInventory = findViewById(R.id.cardInventory);
        cardInventory.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicInventoryActivity.class);
            startActivity(intent);
        });
        
        // Vaccination Records
        MaterialCardView cardRecords = findViewById(R.id.cardRecords);
        cardRecords.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicVaccinationActivity.class);
            startActivity(intent);
        });
        
        // Time Slots Management
        MaterialCardView cardTimeSlots = findViewById(R.id.cardTimeSlots);
        cardTimeSlots.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicTimeSlotsActivity.class);
            startActivity(intent);
        });
        
        // Waiting List
        MaterialCardView cardWaitingList = findViewById(R.id.cardWaitingList);
        cardWaitingList.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicWaitingListActivity.class);
            startActivity(intent);
        });
        
        // Statistics
        MaterialCardView cardStatistics = findViewById(R.id.cardStatistics);
        cardStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(ClinicActivity.this, ClinicStatisticsActivity.class);
            startActivity(intent);
        });
        
        // Profile & Settings
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);
        cardProfile.setOnClickListener(v -> {
            showProfileDialog();
        });
        
        // Logout
        MaterialCardView cardLogout = findViewById(R.id.cardLogout);
        cardLogout.setOnClickListener(v -> {
            showLogoutDialog();
        });
    }
    
    private void showProfileDialog() {
        User user = sessionManager.getCurrentUser();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thông Tin Tài Khoản");
        builder.setMessage(
            "Tên đăng nhập: " + user.getUsername() + "\n" +
            "Email: " + user.getEmail() + "\n" +
            "Vai trò: Clinic/Trung Tâm" + "\n" +
            "ID: " + user.getId()
        );
        builder.setPositiveButton("Đóng", null);
        builder.setNeutralButton("Cài đặt", (dialog, which) -> {
            Intent intent = new Intent(ClinicActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
        builder.show();
    }
    
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc muốn đăng xuất?")
            .setPositiveButton("Đăng xuất", (dialog, which) -> {
                sessionManager.logout();
                Intent intent = new Intent(ClinicActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Hủy", null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadClinicData(); // Refresh data when returning to this activity
    }
    
    @Override
    public void onBackPressed() {
        // Prevent going back, show logout dialog instead
        showLogoutDialog();
    }
}

