package com.example.vaccinationmanagementsystem;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ClinicAppointmentsActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private RecyclerView rvAppointments;
    private TextView tvTotalAppointments;
    private TabLayout tabStatus;
    private List<Appointment> appointmentList;
    private ClinicAppointmentAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_appointments);
        
        databaseHelper = new DatabaseHelper(this);
        appointmentList = new ArrayList<>();
        
        initViews();
        loadAppointments("today");
    }
    
    private void initViews() {
        rvAppointments = findViewById(R.id.rvAppointments);
        tvTotalAppointments = findViewById(R.id.tvTotalAppointments);
        tabStatus = findViewById(R.id.tabStatus);
        
        rvAppointments.setLayoutManager(new LinearLayoutManager(this));
        
        // Custom adapter with actions
        adapter = new ClinicAppointmentAdapter(appointmentList, new ClinicAppointmentAdapter.OnAppointmentActionListener() {
            @Override
            public void onCheckIn(Appointment appointment) {
                handleCheckIn(appointment);
            }
            
            @Override
            public void onComplete(Appointment appointment) {
                handleComplete(appointment);
            }
            
            @Override
            public void onCancel(Appointment appointment) {
                handleCancel(appointment);
            }
            
            @Override
            public void onViewDetails(Appointment appointment) {
                showAppointmentDetails(appointment);
            }
        });
        
        rvAppointments.setAdapter(adapter);
        
        // Setup tabs
        tabStatus.addTab(tabStatus.newTab().setText("Hôm nay"));
        tabStatus.addTab(tabStatus.newTab().setText("Sắp tới"));
        tabStatus.addTab(tabStatus.newTab().setText("Đã hoàn thành"));
        tabStatus.addTab(tabStatus.newTab().setText("Tất cả"));
        
        tabStatus.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                switch (position) {
                    case 0:
                        loadAppointments("today");
                        break;
                    case 1:
                        loadAppointments("upcoming");
                        break;
                    case 2:
                        loadAppointments("completed");
                        break;
                    case 3:
                        loadAppointments("all");
                        break;
                }
            }
            
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    
    private void loadAppointments(String filter) {
        try {
            appointmentList.clear();
            
            List<Appointment> allAppointments;
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            
            switch (filter) {
                case "today":
                    allAppointments = databaseHelper.getAppointmentsByDate(today);
                    break;
                case "upcoming":
                    allAppointments = databaseHelper.getUpcomingAppointments();
                    break;
                case "completed":
                    allAppointments = databaseHelper.getAppointmentsByStatus("completed");
                    break;
                default:
                    allAppointments = databaseHelper.getAllAppointments();
                    break;
            }
            
            if (allAppointments != null) {
                appointmentList.addAll(allAppointments);
            }
            
            tvTotalAppointments.setText("Tổng: " + appointmentList.size() + " lịch hẹn");
            adapter.notifyDataSetChanged();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void handleCheckIn(Appointment appointment) {
        new AlertDialog.Builder(this)
            .setTitle("Check-in Bệnh Nhân")
            .setMessage("Xác nhận check-in cho lịch hẹn #" + appointment.getId() + "?")
            .setPositiveButton("Xác nhận", (dialog, which) -> {
                boolean success = databaseHelper.updateAppointmentStatus(appointment.getId(), "checked_in");
                if (success) {
                    Toast.makeText(this, "Đã check-in thành công", Toast.LENGTH_SHORT).show();
                    
                    // Send notification to patient
                    databaseHelper.addNotification(
                        appointment.getUserId(),
                        "Check-in Thành Công",
                        "Bạn đã check-in thành công. Vui lòng chờ đến lượt.",
                        "appointment"
                    );
                    
                    loadAppointments("today");
                } else {
                    Toast.makeText(this, "Lỗi khi check-in", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }
    
    private void handleComplete(Appointment appointment) {
        // Navigate to vaccination record creation
        new AlertDialog.Builder(this)
            .setTitle("Hoàn Thành Tiêm Chủng")
            .setMessage("Chuyển sang ghi nhận tiêm chủng?")
            .setPositiveButton("Tiếp tục", (dialog, which) -> {
                // Update appointment status
                databaseHelper.updateAppointmentStatus(appointment.getId(), "completed");
                
                // Send notification
                databaseHelper.addNotification(
                    appointment.getUserId(),
                    "Tiêm Chủng Hoàn Thành",
                    "Bạn đã hoàn thành tiêm chủng. Vui lòng theo dõi sức khỏe.",
                    "vaccination"
                );
                
                Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show();
                loadAppointments("today");
            })
            .setNegativeButton("Hủy", null)
            .show();
    }
    
    private void handleCancel(Appointment appointment) {
        new AlertDialog.Builder(this)
            .setTitle("Hủy Lịch Hẹn")
            .setMessage("Bạn có chắc muốn hủy lịch hẹn này?")
            .setPositiveButton("Hủy lịch", (dialog, which) -> {
                boolean success = databaseHelper.updateAppointmentStatus(appointment.getId(), "cancelled");
                if (success) {
                    // Send notification
                    databaseHelper.addNotification(
                        appointment.getUserId(),
                        "Lịch Hẹn Bị Hủy",
                        "Lịch hẹn của bạn đã bị hủy. Vui lòng đặt lịch mới.",
                        "appointment"
                    );
                    
                    Toast.makeText(this, "Đã hủy lịch hẹn", Toast.LENGTH_SHORT).show();
                    loadAppointments("today");
                } else {
                    Toast.makeText(this, "Lỗi khi hủy", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Không", null)
            .show();
    }
    
    private void showAppointmentDetails(Appointment appointment) {
        // Get user info
        User user = databaseHelper.getUserById(appointment.getUserId());
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi Tiết Lịch Hẹn #" + appointment.getId());
        
        String details = "📅 Ngày: " + appointment.getDate() + "\n" +
                        "🕐 Giờ: " + appointment.getTime() + "\n" +
                        "👤 Bệnh nhân: " + (user != null ? user.getFullName() : "N/A") + "\n" +
                        "📞 SĐT: " + (user != null ? user.getPhoneNumber() : "N/A") + "\n" +
                        "📧 Email: " + (user != null ? user.getEmail() : "N/A") + "\n" +
                        "📊 Trạng thái: " + getStatusText(appointment.getStatus());
        
        builder.setMessage(details);
        builder.setPositiveButton("Đóng", null);
        builder.show();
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
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload when coming back
        TabLayout.Tab selectedTab = tabStatus.getTabAt(tabStatus.getSelectedTabPosition());
        if (selectedTab != null) {
            selectedTab.select();
        }
    }
}
