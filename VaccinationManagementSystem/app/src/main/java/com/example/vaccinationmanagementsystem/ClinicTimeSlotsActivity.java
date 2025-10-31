package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ClinicTimeSlotsActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private RecyclerView rvTimeSlots;
    private FloatingActionButton fabAddSlot;
    private TextView tvTotalSlots;
    private List<TimeSlot> slotList;
    private TimeSlotAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_time_slots);
        
        databaseHelper = new DatabaseHelper(this);
        slotList = new ArrayList<>();
        
        initViews();
        loadTimeSlots();
    }
    
    private void initViews() {
        rvTimeSlots = findViewById(R.id.rvTimeSlots);
        fabAddSlot = findViewById(R.id.fabAddSlot);
        tvTotalSlots = findViewById(R.id.tvTotalSlots);
        
        rvTimeSlots.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TimeSlotAdapter(slotList, this::showTimeSlotDetails);
        rvTimeSlots.setAdapter(adapter);
        
        fabAddSlot.setOnClickListener(v -> showAddSlotDialog());
    }
    
    private void loadTimeSlots() {
        try {
            slotList.clear();
            
            // Get time slots for this center
            List<TimeSlot> slots = databaseHelper.getAllTimeSlots();
            
            if (slots != null) {
                slotList.addAll(slots);
            }
            
            tvTotalSlots.setText(String.valueOf(slotList.size()));
            adapter.notifyDataSetChanged();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showTimeSlotDetails(TimeSlot slot) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi Tiết Khung Giờ");
        
        int available = slot.getCapacity() - slot.getBookedCount();
        
        String details = "Ngày: " + slot.getDate() + "\n" +
                        "Giờ: " + slot.getTimeSlot() + "\n" +
                        "Sức chứa: " + slot.getCapacity() + "\n" +
                        "Đã đặt: " + slot.getBookedCount() + "\n" +
                        "Còn trống: " + available + "\n" +
                        "Trạng thái: " + (slot.isAvailable() ? "Hoạt động" : "Đã khóa");
        
        builder.setMessage(details);
        builder.setPositiveButton("Đóng", null);
        builder.setNeutralButton("Cập nhật", (dialog, which) -> {
            showUpdateSlotDialog(slot);
        });
        builder.setNegativeButton("Xóa", (dialog, which) -> {
            showDeleteConfirmation(slot);
        });
        builder.show();
    }
    
    private void showAddSlotDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_time_slot, null);
        
        EditText etDate = dialogView.findViewById(R.id.etDate);
        EditText etTime = dialogView.findViewById(R.id.etTime);
        EditText etMaxCapacity = dialogView.findViewById(R.id.etMaxCapacity);
        
        // Date picker
        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        String date = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
                        etDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
        
        // Time picker
        etTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        int endHour = hourOfDay + 1;
                        String time = String.format("%02d:%02d - %02d:%02d", hourOfDay, minute, endHour, minute);
                        etTime.setText(time);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true);
            timePickerDialog.show();
        });
        
        // Default values
        etMaxCapacity.setText("20");
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm Khung Giờ");
        builder.setView(dialogView);
        builder.setPositiveButton("Tạo", null);
        builder.setNegativeButton("Hủy", null);
        
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button btnCreate = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnCreate.setOnClickListener(v -> {
                String date = etDate.getText().toString().trim();
                String time = etTime.getText().toString().trim();
                String maxCapStr = etMaxCapacity.getText().toString().trim();
                
                if (date.isEmpty() || time.isEmpty() || maxCapStr.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                try {
                    int maxCapacity = Integer.parseInt(maxCapStr);
                    
                    if (maxCapacity <= 0) {
                        Toast.makeText(this, "Sức chứa phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    TimeSlot timeSlot = new TimeSlot();
                    timeSlot.setCenterId(1); // Default center ID
                    timeSlot.setDate(date);
                    timeSlot.setTimeSlot(time);
                    timeSlot.setMaxCapacity(maxCapacity);
                    timeSlot.setCurrentBookings(0);
                    timeSlot.setActive(true);
                    
                    long result = databaseHelper.addTimeSlot(timeSlot);
                    
                    if (result > 0) {
                        Toast.makeText(this, "Đã tạo khung giờ thành công!", Toast.LENGTH_SHORT).show();
                        loadTimeSlots();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(this, "Lỗi khi tạo khung giờ!", Toast.LENGTH_SHORT).show();
                    }
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Số lượng không hợp lệ!", Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
    
    private void showUpdateSlotDialog(TimeSlot slot) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_update_time_slot, null);
        
        EditText etMaxCapacity = dialogView.findViewById(R.id.etMaxCapacity);
        TextView tvSlotInfo = dialogView.findViewById(R.id.tvSlotInfo);
        
        tvSlotInfo.setText(slot.getDate() + " | " + slot.getTimeSlot());
        etMaxCapacity.setText(String.valueOf(slot.getCapacity()));
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập Nhật Khung Giờ");
        builder.setView(dialogView);
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String maxCapStr = etMaxCapacity.getText().toString().trim();
            
            if (!maxCapStr.isEmpty()) {
                int maxCapacity = Integer.parseInt(maxCapStr);
                
                if (maxCapacity < slot.getBookedCount()) {
                    Toast.makeText(this, "Sức chứa không được nhỏ hơn số lượng đã đặt!", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                slot.setMaxCapacity(maxCapacity);
                
                int result = databaseHelper.updateTimeSlot(slot);
                if (result > 0) {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    loadTimeSlots();
                } else {
                    Toast.makeText(this, "Lỗi khi cập nhật!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showDeleteConfirmation(TimeSlot slot) {
        if (slot.getBookedCount() > 0) {
            Toast.makeText(this, "Không thể xóa khung giờ đã có người đặt!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc muốn xóa khung giờ " + slot.getDate() + " " + slot.getTimeSlot() + "?");
        builder.setPositiveButton("Xóa", (dialog, which) -> {
            int result = databaseHelper.deleteTimeSlot(slot.getId());
            if (result > 0) {
                Toast.makeText(this, "Xóa thành công!", Toast.LENGTH_SHORT).show();
                loadTimeSlots();
            } else {
                Toast.makeText(this, "Lỗi khi xóa!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadTimeSlots();
    }
}
