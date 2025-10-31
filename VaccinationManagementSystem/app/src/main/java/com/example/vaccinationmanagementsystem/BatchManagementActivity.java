package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class BatchManagementActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView rvBatches;
    private Button btnAddBatch;
    private List<VaccineBatch> batchList;
    private TextView tvTotalBatches;
    private TextView tvExpiringBatches;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_management);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ admin mới có thể quản lý lô vaccine", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        loadBatches();
    }
    
    private void initViews() {
        rvBatches = findViewById(R.id.rvBatches);
        btnAddBatch = findViewById(R.id.btnAddBatch);
        tvTotalBatches = findViewById(R.id.tvTotalBatches);
        tvExpiringBatches = findViewById(R.id.tvExpiringBatches);
        
        rvBatches.setLayoutManager(new LinearLayoutManager(this));
        batchList = new ArrayList<>();
        
        // Setup adapter
        BatchAdapter adapter = new BatchAdapter(batchList, batch -> showBatchDetails(batch));
        rvBatches.setAdapter(adapter);
        
        btnAddBatch.setOnClickListener(v -> showAddBatchDialog());
    }
    
    private void loadBatches() {
        try {
            batchList.clear();
            List<VaccineBatch> batchesFromDB = databaseHelper.getAllBatches();
            
            if (batchesFromDB != null && !batchesFromDB.isEmpty()) {
                batchList.addAll(batchesFromDB);
            } else {
                // Add sample data if empty
                addSampleBatches();
            }
            
            if (tvTotalBatches != null) {
                tvTotalBatches.setText("Tổng số lô: " + batchList.size());
            }
            
            // Count expiring batches (< 30 days)
            int expiringCount = 0;
            for (VaccineBatch batch : batchList) {
                if (batch.getDaysUntilExpiry() < 30) {
                    expiringCount++;
                }
            }
            
            if (tvExpiringBatches != null) {
                tvExpiringBatches.setText("⚠️ Sắp hết hạn: " + expiringCount);
            }
            
            BatchAdapter adapter = (BatchAdapter) rvBatches.getAdapter();
            if (adapter != null) {
                adapter.updateData(batchList);
            }
            
            Toast.makeText(this, "Đã tải " + batchList.size() + " lô vaccine", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void addSampleBatches() {
        // Get vaccine IDs (assume they exist or use 1)
        VaccineBatch batch1 = new VaccineBatch(1, "PF2024001", 1000, "2024-01-01", "2025-06-01", 1);
        batch1.setUsedQuantity(450);
        batch1.setWastedQuantity(10);
        batch1.setVaccineName("COVID-19 Pfizer");
        batch1.setCenterName("Trung tâm Y tế Quận 1");
        
        VaccineBatch batch2 = new VaccineBatch(1, "MD2024002", 800, "2024-01-10", "2024-12-15", 2);
        batch2.setUsedQuantity(600);
        batch2.setWastedQuantity(5);
        batch2.setVaccineName("COVID-19 Moderna");
        batch2.setCenterName("Bệnh viện Chợ Rẫy");
        
        VaccineBatch batch3 = new VaccineBatch(1, "AZ2024003", 500, "2024-02-01", "2025-01-15", 1);
        batch3.setUsedQuantity(200);
        batch3.setWastedQuantity(15);
        batch3.setVaccineName("COVID-19 AstraZeneca");
        batch3.setCenterName("Trung tâm Y tế Quận 3");
        
        databaseHelper.addVaccineBatch(batch1);
        databaseHelper.addVaccineBatch(batch2);
        databaseHelper.addVaccineBatch(batch3);
        
        batchList.add(batch1);
        batchList.add(batch2);
        batchList.add(batch3);
    }
    
    private void showBatchDetails(VaccineBatch batch) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("💉 Lô: " + batch.getBatchNumber());
        
        String status = batch.getDaysUntilExpiry() < 30 ? "⚠️ SẮP HẾT HẠN" : "✅ Bình thường";
        
        builder.setMessage(
            "Vaccine: " + batch.getVaccineName() + "\n" +
            "Trung tâm: " + batch.getCenterName() + "\n\n" +
            "📊 THỐNG KÊ:\n" +
            "• Tổng số: " + batch.getQuantity() + " liều\n" +
            "• Đã sử dụng: " + batch.getUsedQuantity() + " (" + String.format("%.1f%%", batch.getUsageRate()) + ")\n" +
            "• Lãng phí: " + batch.getWastedQuantity() + " (" + String.format("%.1f%%", batch.getWastageRate()) + ")\n" +
            "• Còn lại: " + batch.getAvailableQuantity() + " liều\n\n" +
            "📅 THỜI GIAN:\n" +
            "• Ngày nhận: " + batch.getReceivedDate() + "\n" +
            "• Hạn sử dụng: " + batch.getExpiryDate() + "\n" +
            "• Còn lại: " + batch.getDaysUntilExpiry() + " ngày\n\n" +
            "Trạng thái: " + status
        );
        
        builder.setPositiveButton("OK", null);
        builder.setNeutralButton("Cập nhật số liệu", (dialog, which) -> showUpdateBatchDialog(batch));
        builder.show();
    }
    
    private void showUpdateBatchDialog(VaccineBatch batch) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        final EditText etUsed = new EditText(this);
        etUsed.setHint("Số liều đã sử dụng");
        etUsed.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUsed.setText(String.valueOf(batch.getUsedQuantity()));
        layout.addView(etUsed);
        
        final EditText etWasted = new EditText(this);
        etWasted.setHint("Số liều lãng phí");
        etWasted.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etWasted.setText(String.valueOf(batch.getWastedQuantity()));
        layout.addView(etWasted);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập nhật lô " + batch.getBatchNumber());
        builder.setView(layout);
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            int used = Integer.parseInt(etUsed.getText().toString());
            int wasted = Integer.parseInt(etWasted.getText().toString());
            
            databaseHelper.updateBatchUsage(batch.getId(), used, wasted);
            Toast.makeText(this, "✅ Đã cập nhật!", Toast.LENGTH_SHORT).show();
            loadBatches();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showAddBatchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        final Spinner spVaccine = new Spinner(this);
        ArrayAdapter<String> vaccineAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"COVID-19 Pfizer", "COVID-19 Moderna", "Cúm mùa", "Viêm gan B"});
        spVaccine.setAdapter(vaccineAdapter);
        layout.addView(spVaccine);
        
        final EditText etBatchNumber = new EditText(this);
        etBatchNumber.setHint("Số lô (VD: PF2024001)");
        layout.addView(etBatchNumber);
        
        final EditText etQuantity = new EditText(this);
        etQuantity.setHint("Số lượng");
        etQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etQuantity);
        
        final EditText etReceivedDate = new EditText(this);
        etReceivedDate.setHint("Ngày nhận (YYYY-MM-DD)");
        etReceivedDate.setFocusable(false);
        etReceivedDate.setOnClickListener(v -> showDatePicker(etReceivedDate));
        layout.addView(etReceivedDate);
        
        final EditText etExpiryDate = new EditText(this);
        etExpiryDate.setHint("Ngày hết hạn (YYYY-MM-DD)");
        etExpiryDate.setFocusable(false);
        etExpiryDate.setOnClickListener(v -> showDatePicker(etExpiryDate));
        layout.addView(etExpiryDate);
        
        final Spinner spCenter = new Spinner(this);
        ArrayAdapter<String> centerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Trung tâm Y tế Quận 1", "Bệnh viện Chợ Rẫy", "Trung tâm Y tế Quận 5"});
        spCenter.setAdapter(centerAdapter);
        layout.addView(spCenter);
        
        builder.setView(layout);
        builder.setTitle("Thêm Lô Vaccine Mới");
        
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String batchNumber = etBatchNumber.getText().toString().trim();
            String quantityStr = etQuantity.getText().toString().trim();
            String receivedDate = etReceivedDate.getText().toString().trim();
            String expiryDate = etExpiryDate.getText().toString().trim();
            
            if (batchNumber.isEmpty() || quantityStr.isEmpty() || receivedDate.isEmpty() || expiryDate.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            
            int quantity = Integer.parseInt(quantityStr);
            
            // Use default values: vaccineId = 1, centerId = 1
            VaccineBatch batch = new VaccineBatch(1, batchNumber, quantity, receivedDate, expiryDate, 1);
            batch.setVaccineName(spVaccine.getSelectedItem().toString());
            batch.setCenterName(spCenter.getSelectedItem().toString());
            
            long result = databaseHelper.addVaccineBatch(batch);
            if (result > 0) {
                Toast.makeText(this, "Đã thêm lô vaccine thành công!", Toast.LENGTH_SHORT).show();
                loadBatches();
            } else {
                Toast.makeText(this, "Lỗi khi thêm lô vaccine", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
                    editText.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

