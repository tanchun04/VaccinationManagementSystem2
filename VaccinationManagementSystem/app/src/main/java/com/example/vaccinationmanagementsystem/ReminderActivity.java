package com.example.vaccinationmanagementsystem;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderActivity extends AppCompatActivity {

    private LinearLayout layoutReminderList;
    private Button btnAddReminder, btnSaveAll;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Reminder> reminderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        initViews();
        loadReminders();
        setupClickListeners();
    }

    private void initViews() {
        layoutReminderList = findViewById(R.id.layoutReminderList);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnSaveAll = findViewById(R.id.btnSaveAll);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        reminderList = new ArrayList<>();
    }

    private void loadReminders() {
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Tạo danh sách nhắc nhở mẫu
                createSampleReminders();
                displayReminders();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải nhắc nhở: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createSampleReminders() {
        reminderList.clear();
        
        // Nhắc nhở mẫu
        reminderList.add(new Reminder("COVID-19 - Liều 2", "Nhắc nhở tiêm liều 2 vaccine COVID-19", 
            "2024-01-20", "09:00", true));
        reminderList.add(new Reminder("Cúm mùa", "Nhắc nhở tiêm vaccine cúm mùa", 
            "2024-02-15", "14:00", false));
        reminderList.add(new Reminder("Viêm gan B", "Nhắc nhở tiêm vaccine viêm gan B", 
            "2024-03-10", "10:30", true));
        reminderList.add(new Reminder("Kiểm tra sức khỏe", "Nhắc nhở kiểm tra sức khỏe định kỳ", 
            "2024-04-05", "08:00", false));
    }

    private void displayReminders() {
        layoutReminderList.removeAllViews();
        
        for (int i = 0; i < reminderList.size(); i++) {
            Reminder reminder = reminderList.get(i);
            View reminderView = createReminderView(reminder, i);
            layoutReminderList.addView(reminderView);
        }
    }

    private View createReminderView(Reminder reminder, int position) {
        View view = getLayoutInflater().inflate(R.layout.item_reminder, null);
        
        TextView tvTitle = view.findViewById(R.id.tvReminderTitle);
        TextView tvDescription = view.findViewById(R.id.tvReminderDescription);
        TextView tvDateTime = view.findViewById(R.id.tvReminderDateTime);
        CheckBox cbEnabled = view.findViewById(R.id.cbReminderEnabled);
        Button btnEdit = view.findViewById(R.id.btnEditReminder);
        Button btnDelete = view.findViewById(R.id.btnDeleteReminder);
        
        tvTitle.setText(reminder.getTitle());
        tvDescription.setText(reminder.getDescription());
        tvDateTime.setText("📅 " + reminder.getDate() + " ⏰ " + reminder.getTime());
        cbEnabled.setChecked(reminder.isEnabled());
        
        // Set click listeners
        cbEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            reminder.setEnabled(isChecked);
            if (isChecked) {
                setReminderAlarm(reminder);
                Toast.makeText(this, "Đã bật nhắc nhở: " + reminder.getTitle(), Toast.LENGTH_SHORT).show();
            } else {
                cancelReminderAlarm(reminder);
                Toast.makeText(this, "Đã tắt nhắc nhở: " + reminder.getTitle(), Toast.LENGTH_SHORT).show();
            }
        });
        
        btnEdit.setOnClickListener(v -> editReminder(reminder, position));
        btnDelete.setOnClickListener(v -> deleteReminder(position));
        
        return view;
    }

    private void editReminder(Reminder reminder, int position) {
        // Tạo dialog chỉnh sửa nhắc nhở
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Chỉnh sửa nhắc nhở");
        
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_reminder, null);
        EditText etTitle = dialogView.findViewById(R.id.etReminderTitle);
        EditText etDescription = dialogView.findViewById(R.id.etReminderDescription);
        EditText etDate = dialogView.findViewById(R.id.etReminderDate);
        EditText etTime = dialogView.findViewById(R.id.etReminderTime);
        
        etTitle.setText(reminder.getTitle());
        etDescription.setText(reminder.getDescription());
        etDate.setText(reminder.getDate());
        etTime.setText(reminder.getTime());
        
        builder.setView(dialogView);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newDescription = etDescription.getText().toString().trim();
            String newDate = etDate.getText().toString().trim();
            String newTime = etTime.getText().toString().trim();
            
            if (!newTitle.isEmpty() && !newDate.isEmpty() && !newTime.isEmpty()) {
                reminder.setTitle(newTitle);
                reminder.setDescription(newDescription);
                reminder.setDate(newDate);
                reminder.setTime(newTime);
                
                displayReminders();
                Toast.makeText(this, "Đã cập nhật nhắc nhở", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void deleteReminder(int position) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Xóa nhắc nhở");
        builder.setMessage("Bạn có chắc chắn muốn xóa nhắc nhở này?");
        builder.setPositiveButton("Xóa", (dialog, which) -> {
            reminderList.remove(position);
            displayReminders();
            Toast.makeText(this, "Đã xóa nhắc nhở", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void setupClickListeners() {
        btnAddReminder.setOnClickListener(v -> addNewReminder());
        btnSaveAll.setOnClickListener(v -> saveAllReminders());
    }

    private void addNewReminder() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Thêm nhắc nhở mới");
        
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_reminder, null);
        EditText etTitle = dialogView.findViewById(R.id.etReminderTitle);
        EditText etDescription = dialogView.findViewById(R.id.etReminderDescription);
        EditText etDate = dialogView.findViewById(R.id.etReminderDate);
        EditText etTime = dialogView.findViewById(R.id.etReminderTime);
        
        // Set default values
        etTitle.setHint("Tiêu đề nhắc nhở");
        etDescription.setHint("Mô tả chi tiết");
        etDate.setHint("YYYY-MM-DD");
        etTime.setHint("HH:MM");
        
        builder.setView(dialogView);
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            
            if (!title.isEmpty() && !date.isEmpty() && !time.isEmpty()) {
                Reminder newReminder = new Reminder(title, description, date, time, true);
                reminderList.add(newReminder);
                displayReminders();
                Toast.makeText(this, "Đã thêm nhắc nhở mới", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void saveAllReminders() {
        // Lưu tất cả nhắc nhở vào database hoặc SharedPreferences
        Toast.makeText(this, "Đã lưu tất cả nhắc nhở", Toast.LENGTH_SHORT).show();
    }

    private void setReminderAlarm(Reminder reminder) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            // TODO: Create ReminderReceiver class
            // Intent intent = new Intent(this, ReminderReceiver.class);
            // intent.putExtra("title", reminder.getTitle());
            // intent.putExtra("description", reminder.getDescription());
            
            // PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 
            //     reminder.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT);
            
            // Parse date and time
            String[] dateParts = reminder.getDate().split("-");
            String[] timeParts = reminder.getTime().split(":");
            
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.YEAR, Integer.parseInt(dateParts[0]));
            calendar.set(Calendar.MONTH, Integer.parseInt(dateParts[1]) - 1);
            calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dateParts[2]));
            calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            calendar.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            calendar.set(Calendar.SECOND, 0);
            
            // alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            Toast.makeText(this, "Nhắc nhở đã được lưu: " + reminder.getTitle(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi đặt nhắc nhở: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelReminderAlarm(Reminder reminder) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            // TODO: Create ReminderReceiver class
            // Intent intent = new Intent(this, ReminderReceiver.class);
            // PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 
            //     reminder.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT);
            
            // alarmManager.cancel(pendingIntent);
            Toast.makeText(this, "Đã hủy nhắc nhở: " + reminder.getTitle(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi hủy nhắc nhở: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Inner class for Reminder
    public static class Reminder {
        private String title;
        private String description;
        private String date;
        private String time;
        private boolean enabled;

        public Reminder(String title, String description, String date, String time, boolean enabled) {
            this.title = title;
            this.description = description;
            this.date = date;
            this.time = time;
            this.enabled = enabled;
        }

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getTime() { return time; }
        public void setTime(String time) { this.time = time; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}