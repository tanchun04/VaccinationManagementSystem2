package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppointmentActivity extends AppCompatActivity implements AppointmentAdapter.OnAppointmentClickListener {

    private RecyclerView recyclerViewAppointments;
    private TextView tvNoAppointments, tvAppointmentCount;
    private Button btnBookNew, btnRefresh;
    private AppointmentAdapter appointmentAdapter;
    private List<Appointment> appointmentList;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment);

        initViews();
        loadAppointments();
        setupClickListeners();
    }

    private void initViews() {
        recyclerViewAppointments = findViewById(R.id.recyclerViewAppointments);
        tvNoAppointments = findViewById(R.id.tvNoAppointments);
        tvAppointmentCount = findViewById(R.id.tvAppointmentCount);
        btnBookNew = findViewById(R.id.btnBookNew);
        btnRefresh = findViewById(R.id.btnRefresh);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        appointmentList = new ArrayList<>();
        
        // Setup RecyclerView
        appointmentAdapter = new AppointmentAdapter(this, appointmentList, this);
        recyclerViewAppointments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewAppointments.setAdapter(appointmentAdapter);
    }

    private void loadAppointments() {
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                appointmentList.clear();
                List<Appointment> appointments = databaseHelper.getUserAppointments(currentUser.getId());
                appointmentList.addAll(appointments);
                
                // Cập nhật UI
                updateUI();
                
                // Cập nhật adapter
                appointmentAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải lịch hẹn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUI() {
        if (appointmentList.isEmpty()) {
            recyclerViewAppointments.setVisibility(View.GONE);
            tvNoAppointments.setVisibility(View.VISIBLE);
            tvAppointmentCount.setText("Bạn chưa có lịch hẹn nào");
        } else {
            recyclerViewAppointments.setVisibility(View.VISIBLE);
            tvNoAppointments.setVisibility(View.GONE);
            tvAppointmentCount.setText("Tổng cộng: " + appointmentList.size() + " lịch hẹn");
        }
    }

    private void setupClickListeners() {
        btnBookNew.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScheduleActivity.class);
            startActivity(intent);
        });
        
        btnRefresh.setOnClickListener(v -> {
            loadAppointments();
            Toast.makeText(this, "Đã làm mới danh sách lịch hẹn", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onAppointmentClick(Appointment appointment) {
        // Xử lý khi click vào lịch hẹn
        showAppointmentDetails(appointment);
    }

    @Override
    public void onRescheduleClick(Appointment appointment) {
        // Chuyển đến màn hình đặt lịch mới với thông tin cũ
        Intent intent = new Intent(this, ScheduleActivity.class);
        intent.putExtra("reschedule_appointment", true);
        intent.putExtra("appointment_id", appointment.getId());
        startActivity(intent);
    }

    @Override
    public void onCancelClick(Appointment appointment) {
        // Hủy lịch hẹn
        cancelAppointment(appointment);
    }

    private void showAppointmentDetails(Appointment appointment) {
        String details = "📅 Chi tiết lịch hẹn\n\n" +
                "💉 Vaccine: " + appointment.getVaccineName() + "\n" +
                "🏥 Địa điểm: " + appointment.getLocation() + "\n" +
                "📅 Ngày: " + appointment.getAppointmentDate() + "\n" +
                "⏰ Giờ: " + appointment.getAppointmentTime() + "\n" +
                "🕐 Khung giờ: " + appointment.getTimeSlot() + "\n" +
                "📊 Trạng thái: " + appointment.getStatus() + "\n" +
                "📝 Ghi chú: " + (appointment.getNotes().isEmpty() ? "Không có" : appointment.getNotes()) + "\n" +
                "📅 Ngày tạo: " + appointment.getCreatedAt();
        
        Toast.makeText(this, details, Toast.LENGTH_LONG).show();
    }

    private void cancelAppointment(Appointment appointment) {
        try {
            // Cập nhật trạng thái thành "Đã hủy"
            boolean success = databaseHelper.updateAppointmentStatus(appointment.getId(), "Đã hủy");
            if (success) {
                Toast.makeText(this, "Đã hủy lịch hẹn thành công", Toast.LENGTH_SHORT).show();
                
                // Thêm thông báo
                User currentUser = sessionManager.getCurrentUser();
                if (currentUser != null) {
                    Notification notification = new Notification();
                    notification.setUserId(currentUser.getId());
                    notification.setTitle("Hủy lịch hẹn");
                    notification.setMessage("Bạn đã hủy lịch hẹn tiêm " + appointment.getVaccineName() + 
                        " vào " + appointment.getAppointmentDate());
                    notification.setType("appointment");
                    notification.setRead(false);
                    notification.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                        Locale.getDefault()).format(new Date()));
                    databaseHelper.addNotification(notification);
                }
                
                loadAppointments();
            } else {
                Toast.makeText(this, "Có lỗi khi hủy lịch hẹn", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Làm mới danh sách khi quay lại màn hình
        loadAppointments();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}