package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ClinicWaitingListActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private RecyclerView rvWaitingList;
    private TextView tvTotalWaiting, tvHighPriority;
    private TabLayout tabPriority;
    private List<WaitingList> waitingList;
    private WaitingListAdapter adapter;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_waiting_list);
        
        databaseHelper = new DatabaseHelper(this);
        waitingList = new ArrayList<>();
        
        initViews();
        loadWaitingList("all");
    }
    
    private void initViews() {
        rvWaitingList = findViewById(R.id.rvWaitingList);
        tvTotalWaiting = findViewById(R.id.tvTotalWaiting);
        tvHighPriority = findViewById(R.id.tvHighPriority);
        tabPriority = findViewById(R.id.tabPriority);
        
        rvWaitingList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WaitingListAdapter(waitingList, databaseHelper, this::showEntryDetails);
        rvWaitingList.setAdapter(adapter);
        
        // Setup tabs
        tabPriority.addTab(tabPriority.newTab().setText("Tất cả"));
        tabPriority.addTab(tabPriority.newTab().setText("Ưu tiên cao"));
        tabPriority.addTab(tabPriority.newTab().setText("Đang chờ"));
        tabPriority.addTab(tabPriority.newTab().setText("Đã liên hệ"));
        tabPriority.addTab(tabPriority.newTab().setText("Đã xếp lịch"));
        
        tabPriority.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                switch (position) {
                    case 0:
                        loadWaitingList("all");
                        break;
                    case 1:
                        loadWaitingList("high_priority");
                        break;
                    case 2:
                        loadWaitingList("pending");
                        break;
                    case 3:
                        loadWaitingList("contacted");
                        break;
                    case 4:
                        loadWaitingList("scheduled");
                        break;
                }
            }
            
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    
    private void loadWaitingList(String filter) {
        try {
            waitingList.clear();
            
            List<WaitingList> entries;
            
            switch (filter) {
                case "high_priority":
                    entries = databaseHelper.getHighPriorityWaitingList();
                    break;
                case "pending":
                    entries = databaseHelper.getWaitingListByStatus("pending");
                    break;
                case "contacted":
                    entries = databaseHelper.getWaitingListByStatus("contacted");
                    break;
                case "scheduled":
                    entries = databaseHelper.getWaitingListByStatus("scheduled");
                    break;
                default:
                    entries = databaseHelper.getAllWaitingList();
                    break;
            }
            
            if (entries != null) {
                waitingList.addAll(entries);
            }
            
            // Count high priority
            int highPriorityCount = 0;
            for (WaitingList entry : waitingList) {
                if (entry.getPriorityScore() >= 8) {
                    highPriorityCount++;
                }
            }
            
            tvTotalWaiting.setText(String.valueOf(waitingList.size()));
            tvHighPriority.setText(String.valueOf(highPriorityCount));
            adapter.notifyDataSetChanged();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showEntryDetails(WaitingList entry) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi Tiết Danh Sách Chờ");
        
        User user = databaseHelper.getUserById(entry.getUserId());
        String userName = user != null ? user.getFullName() : "User #" + entry.getUserId();
        String userPhone = user != null ? user.getPhoneNumber() : "N/A";
        
        String priorityLevel = "Thấp";
        if (entry.getPriorityScore() >= 8) {
            priorityLevel = "Cao ⚠️";
        } else if (entry.getPriorityScore() >= 5) {
            priorityLevel = "Trung bình";
        }
        
        String details = "Họ tên: " + userName + "\n" +
                        "SĐT: " + userPhone + "\n" +
                        "Vaccine: " + entry.getVaccineType() + "\n" +
                        "Độ ưu tiên: " + entry.getPriorityScore() + " (" + priorityLevel + ")\n" +
                        "Trạng thái: " + entry.getStatus() + "\n" +
                        "Ngày đăng ký: " + entry.getAddedAt();
        
        builder.setMessage(details);
        builder.setPositiveButton("Đóng", null);
        
        // Show different options based on status
        if ("pending".equals(entry.getStatus())) {
            builder.setNeutralButton("Liên hệ", (dialog, which) -> {
                updateWaitingListStatus(entry, "contacted");
            });
            builder.setNegativeButton("Xếp lịch", (dialog, which) -> {
                showScheduleAppointmentDialog(entry);
            });
        } else if ("contacted".equals(entry.getStatus())) {
            builder.setNeutralButton("Xếp lịch", (dialog, which) -> {
                showScheduleAppointmentDialog(entry);
            });
        }
        
        builder.show();
    }
    
    private void updateWaitingListStatus(WaitingList entry, String newStatus) {
        entry.setStatus(newStatus);
        int result = databaseHelper.updateWaitingList(entry);
        
        if (result > 0) {
            Toast.makeText(this, "Cập nhật trạng thái thành công!", Toast.LENGTH_SHORT).show();
            
            // Gửi thông báo phù hợp tới bệnh nhân
            String title = "Cập nhật danh sách chờ";
            String message;
            String type = "waiting_list";
            
            if ("contacted".equals(newStatus)) {
                message = "Trung tâm đã liên hệ với bạn về lịch tiêm " + entry.getVaccineType() + ".";
            } else if ("scheduled".equals(newStatus)) {
                title = "Đã xếp lịch tiêm";
                message = "Bạn đã được xếp lịch tiêm " + entry.getVaccineType() + ". Vui lòng kiểm tra mục lịch hẹn.";
                type = "appointment";
            } else {
                message = "Trạng thái danh sách chờ của bạn đã được cập nhật.";
            }
            
            databaseHelper.addNotification(entry.getUserId(), title, message, type);
            loadWaitingList("all");
        } else {
            Toast.makeText(this, "Lỗi khi cập nhật!", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showScheduleAppointmentDialog(WaitingList entry) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_schedule_appointment, null);
        
        EditText etDate = dialogView.findViewById(R.id.etDate);
        Spinner spTimeSlot = dialogView.findViewById(R.id.spTimeSlot);
        
        // Load available time slots
        List<TimeSlot> timeSlots = databaseHelper.getAllTimeSlots();
        List<String> slotOptions = new ArrayList<>();
        final List<TimeSlot> availableSlots = new ArrayList<>();
        
        if (timeSlots != null) {
            for (TimeSlot slot : timeSlots) {
                int available = slot.getCapacity() - slot.getBookedCount();
                if (available > 0 && slot.isAvailable()) {
                    slotOptions.add(slot.getDate() + " | " + slot.getTimeSlot() + " (" + available + " chỗ)");
                    availableSlots.add(slot);
                }
            }
        }
        
        ArrayAdapter<String> slotAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, slotOptions);
        slotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTimeSlot.setAdapter(slotAdapter);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xếp Lịch Hẹn");
        builder.setView(dialogView);
        builder.setPositiveButton("Xác nhận", (dialog, which) -> {
            if (spTimeSlot.getSelectedItemPosition() >= 0) {
                TimeSlot selectedSlot = availableSlots.get(spTimeSlot.getSelectedItemPosition());
                
                // Create appointment
                Appointment appointment = new Appointment();
                String scheduledDate = selectedSlot.getDate();
                String scheduledTime = selectedSlot.getTimeSlot();
                
                appointment.setUserId(entry.getUserId());
                appointment.setDate(scheduledDate);
                appointment.setAppointmentDate(scheduledDate);
                appointment.setTime(scheduledTime);
                appointment.setAppointmentTime(scheduledTime);
                appointment.setTimeSlot(scheduledTime);
                appointment.setVaccineName(entry.getVaccineType());
                appointment.setVaccineType(entry.getVaccineType());
                appointment.setLocation("Trung tâm tiêm chủng");
                appointment.setNotes("Đặt từ danh sách chờ");
                appointment.setStatus("confirmed");
                appointment.setCreatedAt(dateFormat.format(Calendar.getInstance().getTime()));
                
                boolean result = databaseHelper.addAppointment(appointment);
                
                if (result) {
                    // Update time slot booking count
                    selectedSlot.setCurrentBookings(selectedSlot.getBookedCount() + 1);
                    databaseHelper.updateTimeSlot(selectedSlot);
                    
                    // Update waiting list status
                    entry.setPreferredDate(scheduledDate);
                    updateWaitingListStatus(entry, "scheduled");
                    
                    Toast.makeText(this, "Đã xếp lịch thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Lỗi khi tạo lịch hẹn!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadWaitingList("all");
    }
}
