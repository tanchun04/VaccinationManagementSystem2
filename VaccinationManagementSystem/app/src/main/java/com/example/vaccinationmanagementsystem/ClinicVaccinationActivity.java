package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ClinicVaccinationActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private RecyclerView rvRecords;
    private FloatingActionButton fabAddRecord;
    private TextView tvTotalToday;
    private List<VaccinationRecord> recordList;
    private VaccinationRecordAdapter adapter;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_vaccination);
        
        databaseHelper = new DatabaseHelper(this);
        recordList = new ArrayList<>();
        
        initViews();
        loadRecords();
    }
    
    private void initViews() {
        rvRecords = findViewById(R.id.rvRecords);
        fabAddRecord = findViewById(R.id.fabAddRecord);
        tvTotalToday = findViewById(R.id.tvTotalToday);
        
        rvRecords.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VaccinationRecordAdapter(recordList);
        rvRecords.setAdapter(adapter);
        
        fabAddRecord.setOnClickListener(v -> showAddRecordDialog());
    }
    
    private void loadRecords() {
        try {
            recordList.clear();
            
            // Get today's vaccination records
            String today = dateFormat.format(new Date());
            List<VaccinationRecord> records = databaseHelper.getVaccinationRecordsByDate(today);
            
            if (records != null) {
                recordList.addAll(records);
            }
            
            tvTotalToday.setText(String.valueOf(recordList.size()));
            adapter.notifyDataSetChanged();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showAddRecordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_vaccination_record, null);
        
        EditText etUserId = dialogView.findViewById(R.id.etUserId);
        EditText etAppointmentId = dialogView.findViewById(R.id.etAppointmentId);
        Spinner spBatch = dialogView.findViewById(R.id.spBatch);
        EditText etDoseNumber = dialogView.findViewById(R.id.etDoseNumber);
        EditText etTotalDoses = dialogView.findViewById(R.id.etTotalDoses);
        EditText etNextDoseDate = dialogView.findViewById(R.id.etNextDoseDate);
        EditText etDoctorName = dialogView.findViewById(R.id.etDoctorName);
        EditText etNotes = dialogView.findViewById(R.id.etNotes);
        
        // Load available batches
        List<VaccineBatch> batches = databaseHelper.getAllBatches();
        List<String> batchNumbers = new ArrayList<>();
        if (batches != null) {
            for (VaccineBatch batch : batches) {
                int available = batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity();
                if (available > 0) {
                    batchNumbers.add(batch.getBatchNumber() + " (" + available + " liều)");
                }
            }
        }
        
        ArrayAdapter<String> batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batchNumbers);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBatch.setAdapter(batchAdapter);
        
        // Date picker for next dose
        etNextDoseDate.setOnClickListener(v -> showDatePicker(etNextDoseDate));
        
        // Default values
        etDoseNumber.setText("1");
        etTotalDoses.setText("2");
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ghi Nhận Tiêm Chủng");
        builder.setView(dialogView);
        builder.setPositiveButton("Lưu", null);
        builder.setNegativeButton("Hủy", null);
        
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String userIdStr = etUserId.getText().toString().trim();
                String appointmentIdStr = etAppointmentId.getText().toString().trim();
                String selectedBatch = spBatch.getSelectedItem() != null ? spBatch.getSelectedItem().toString() : "";
                String doseNumberStr = etDoseNumber.getText().toString().trim();
                String totalDosesStr = etTotalDoses.getText().toString().trim();
                String nextDoseDate = etNextDoseDate.getText().toString().trim();
                String doctorName = etDoctorName.getText().toString().trim();
                String notes = etNotes.getText().toString().trim();
                
                if (userIdStr.isEmpty() || selectedBatch.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                try {
                    int userId = Integer.parseInt(userIdStr);
                    int appointmentId = appointmentIdStr.isEmpty() ? 0 : Integer.parseInt(appointmentIdStr);
                    int doseNumber = Integer.parseInt(doseNumberStr);
                    int totalDoses = Integer.parseInt(totalDosesStr);
                    
                    // Extract batch number from spinner selection
                    String batchNumber = selectedBatch.split(" \\(")[0];
                    
                    // Get user and vaccine info
                    User user = databaseHelper.getUserById(userId);
                    if (user == null) {
                        Toast.makeText(this, "Không tìm thấy người dùng!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Find batch and update quantity
                    VaccineBatch batch = findBatchByNumber(batchNumber);
                    if (batch == null) {
                        Toast.makeText(this, "Không tìm thấy lô vaccine!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    int available = batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity();
                    if (available <= 0) {
                        Toast.makeText(this, "Lô vaccine đã hết!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Save vaccination record
                    String date = dateFormat.format(new Date());
                    String vaccineName = "Vaccine Batch " + batchNumber;
                    
                    boolean success = databaseHelper.addVaccinationRecord(
                        userId,
                        vaccineName,
                        date,
                        batchNumber,
                        doseNumber,
                        totalDoses,
                        nextDoseDate,
                        doctorName.isEmpty() ? "Clinic Staff" : doctorName,
                        notes.isEmpty() ? "Không có" : notes
                    );
                    
                    if (success) {
                        // Update batch quantity
                        batch.setUsedQuantity(batch.getUsedQuantity() + 1);
                        databaseHelper.updateVaccineBatch(batch);
                        
                        // Update appointment status if provided
                        if (appointmentId > 0) {
                            databaseHelper.updateAppointmentStatus(appointmentId, "completed");
                        }
                        
                        // Send notification to citizen
                        databaseHelper.addNotification(
                            userId,
                            "Đã hoàn thành tiêm chủng",
                            "Bạn đã được tiêm vaccine " + vaccineName + " vào " + date,
                            "vaccination"
                        );
                        
                        Toast.makeText(this, "Lưu thành công! Đã gửi thông báo đến bệnh nhân.", Toast.LENGTH_SHORT).show();
                        loadRecords();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(this, "Lỗi khi lưu hồ sơ!", Toast.LENGTH_SHORT).show();
                    }
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "ID không hợp lệ!", Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
    
    private VaccineBatch findBatchByNumber(String batchNumber) {
        List<VaccineBatch> batches = databaseHelper.getAllBatches();
        if (batches != null) {
            for (VaccineBatch batch : batches) {
                if (batch.getBatchNumber().equals(batchNumber)) {
                    return batch;
                }
            }
        }
        return null;
    }
    
    private void showDatePicker(EditText editText) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    cal.set(year, month, dayOfMonth);
                    editText.setText(dateFormat.format(cal.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        picker.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }
    
    // Adapter for vaccination records
    private class VaccinationRecordAdapter extends RecyclerView.Adapter<VaccinationRecordAdapter.ViewHolder> {
        
        private List<VaccinationRecord> records;
        
        public VaccinationRecordAdapter(List<VaccinationRecord> records) {
            this.records = records;
        }
        
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_vaccination_record, parent, false);
            return new ViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            VaccinationRecord record = records.get(position);
            
            User user = databaseHelper.getUserById(record.getUserId());
            String userName = user != null ? user.getFullName() : "User #" + record.getUserId();
            
            holder.tvUserName.setText(userName);
            holder.tvVaccineName.setText(record.getVaccineName());
            holder.tvDate.setText(record.getVaccinationDate());
            holder.tvDose.setText("Mũi " + record.getDoseNumber() + "/" + record.getTotalDoses());
            holder.tvBatchNumber.setText("Lô: " + record.getBatchNumber());
            holder.tvDoctor.setText("BS: " + record.getDoctorName());
        }
        
        @Override
        public int getItemCount() {
            return records.size();
        }
        
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvUserName, tvVaccineName, tvDate, tvDose, tvBatchNumber, tvDoctor;
            
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvUserName = itemView.findViewById(R.id.tvUserName);
                tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvDose = itemView.findViewById(R.id.tvDose);
                tvBatchNumber = itemView.findViewById(R.id.tvBatchNumber);
                tvDoctor = itemView.findViewById(R.id.tvDoctor);
            }
        }
    }
}
