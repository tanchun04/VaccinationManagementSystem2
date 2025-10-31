package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ScheduleActivity extends AppCompatActivity {

    private EditText etFullName, etPhone, etEmail, etNotes;
    private Spinner spinnerVaccine, spinnerLocation, spinnerTimeSlot;
    private TextView tvSelectedDate, tvSelectedTime;
    private Button btnSelectDate, btnSelectTime, btnBookAppointment;
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private String selectedDate = "";
    private String selectedTime = "";
    private String selectedVaccine = "";
    private String selectedLocation = "";
    private String selectedTimeSlot = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        initViews();
        setupSpinners();
        loadUserInfo();
        setupClickListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etNotes = findViewById(R.id.etNotes);
        spinnerVaccine = findViewById(R.id.spinnerVaccine);
        spinnerLocation = findViewById(R.id.spinnerLocation);
        spinnerTimeSlot = findViewById(R.id.spinnerTimeSlot);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
    }

    private void setupSpinners() {
        // Vaccine spinner
        String[] vaccines = {"COVID-19 (Pfizer)", "COVID-19 (Moderna)", "Cúm mùa", "Viêm gan B", 
                           "Sởi - Quai bị - Rubella", "Bạch hầu - Ho gà - Uốn ván", "Thủy đậu"};
        ArrayAdapter<String> vaccineAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, vaccines);
        vaccineAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVaccine.setAdapter(vaccineAdapter);

        // Location spinner
        String[] locations = {"Bệnh viện Bạch Mai", "Bệnh viện Chợ Rẫy", "Bệnh viện Nhi Trung ương", 
                            "Trung tâm Y tế Quận 1", "Trung tâm Y tế Quận 2", "Phòng khám Đa khoa ABC"};
        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, locations);
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLocation.setAdapter(locationAdapter);

        // Time slot spinner
        String[] timeSlots = {"08:00 - 08:30", "08:30 - 09:00", "09:00 - 09:30", "09:30 - 10:00",
                            "10:00 - 10:30", "10:30 - 11:00", "11:00 - 11:30", "11:30 - 12:00",
                            "14:00 - 14:30", "14:30 - 15:00", "15:00 - 15:30", "15:30 - 16:00",
                            "16:00 - 16:30", "16:30 - 17:00", "17:00 - 17:30", "17:30 - 18:00"};
        ArrayAdapter<String> timeSlotAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, timeSlots);
        timeSlotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimeSlot.setAdapter(timeSlotAdapter);

        // Spinner listeners
        spinnerVaccine.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedVaccine = vaccines[position];
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedLocation = locations[position];
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTimeSlot.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedTimeSlot = timeSlots[position];
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadUserInfo() {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            etFullName.setText(currentUser.getFullName());
            etPhone.setText(currentUser.getPhoneNumber());
            etEmail.setText(currentUser.getEmail());
        }
    }

    private void setupClickListeners() {
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnSelectTime.setOnClickListener(v -> showTimePicker());
        btnBookAppointment.setOnClickListener(v -> bookAppointment());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year1, month1, dayOfMonth) -> {
                selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", 
                    year1, month1 + 1, dayOfMonth);
                tvSelectedDate.setText("Ngày: " + selectedDate);
            }, year, month, day);
        
        // Chỉ cho phép chọn từ hôm nay trở đi
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
            (view, hourOfDay, minute1) -> {
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute1);
                tvSelectedTime.setText("Giờ: " + selectedTime);
            }, hour, minute, true);
        timePickerDialog.show();
    }

    private void bookAppointment() {
        if (validateInput()) {
            try {
                User currentUser = sessionManager.getCurrentUser();
                if (currentUser != null) {
                    Appointment appointment = new Appointment();
                    appointment.setUserId(currentUser.getId());
                    appointment.setVaccineName(selectedVaccine);
                    appointment.setLocation(selectedLocation);
                    appointment.setAppointmentDate(selectedDate);
                    appointment.setAppointmentTime(selectedTime);
                    appointment.setTimeSlot(selectedTimeSlot);
                    appointment.setStatus("Đã đặt lịch");
                    appointment.setNotes(etNotes.getText().toString().trim());
                    appointment.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                        Locale.getDefault()).format(new Date()));

                    boolean success = databaseHelper.addAppointment(appointment);
                    if (success) {
                        Toast.makeText(this, "Đặt lịch thành công! Vui lòng kiểm tra trong 'Lịch hẹn của tôi'", 
                            Toast.LENGTH_LONG).show();
                        
                        // Thêm thông báo
                        Notification notification = new Notification();
                        notification.setUserId(currentUser.getId());
                        notification.setTitle("Đặt lịch thành công");
                        notification.setMessage("Bạn đã đặt lịch tiêm " + selectedVaccine + " thành công vào " + selectedDate + " " + selectedTime);
                        notification.setType("appointment");
                        notification.setRead(false);
                        notification.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                            Locale.getDefault()).format(new Date()));
                        databaseHelper.addNotification(notification);
                        
                        finish();
                    } else {
                        Toast.makeText(this, "Có lỗi xảy ra khi đặt lịch. Vui lòng thử lại!", 
                            Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateInput() {
        if (etFullName.getText().toString().trim().isEmpty()) {
            etFullName.setError("Vui lòng nhập họ tên");
            return false;
        }
        if (etPhone.getText().toString().trim().isEmpty()) {
            etPhone.setError("Vui lòng nhập số điện thoại");
            return false;
        }
        if (etEmail.getText().toString().trim().isEmpty()) {
            etEmail.setError("Vui lòng nhập email");
            return false;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ngày tiêm", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn giờ tiêm", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}