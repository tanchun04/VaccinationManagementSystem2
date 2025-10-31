package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ClinicInventoryActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private RecyclerView rvBatches;
    private TextView tvTotalBatches, tvTotalVaccines, tvExpiringSoon;
    private FloatingActionButton fabAddBatch;
    private List<VaccineBatch> batchList;
    private VaccineBatchAdapter adapter;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clinic_inventory);
        
        databaseHelper = new DatabaseHelper(this);
        batchList = new ArrayList<>();
        
        initViews();
        loadInventory();
    }
    
    private void initViews() {
        rvBatches = findViewById(R.id.rvBatches);
        tvTotalBatches = findViewById(R.id.tvTotalBatches);
        tvTotalVaccines = findViewById(R.id.tvTotalVaccines);
        tvExpiringSoon = findViewById(R.id.tvExpiringSoon);
        fabAddBatch = findViewById(R.id.fabAddBatch);
        
        rvBatches.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VaccineBatchAdapter(batchList, batch -> {
            showBatchDetails(batch);
        });
        rvBatches.setAdapter(adapter);
        
        fabAddBatch.setOnClickListener(v -> showAddBatchDialog());
    }
    
    private void loadInventory() {
        try {
            batchList.clear();
            List<VaccineBatch> batches = databaseHelper.getAllBatches();
            
            if (batches != null) {
                batchList.addAll(batches);
            }
            
            // Calculate stats
            int totalBatches = batchList.size();
            int totalVaccines = 0;
            int expiringSoon = 0;
            
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, 30); // 30 days from now
            Date thirtyDaysLater = cal.getTime();
            
            for (VaccineBatch batch : batchList) {
                totalVaccines += (batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity());
                
                // Check if expiring soon (within 30 days)
                try {
                    Date expiryDate = dateFormat.parse(batch.getExpiryDate());
                    if (expiryDate != null && expiryDate.before(thirtyDaysLater) && expiryDate.after(new Date())) {
                        expiringSoon++;
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            
            tvTotalBatches.setText(String.valueOf(totalBatches));
            tvTotalVaccines.setText(String.valueOf(totalVaccines));
            tvExpiringSoon.setText(String.valueOf(expiringSoon));
            
            adapter.notifyDataSetChanged();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showBatchDetails(VaccineBatch batch) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi Tiết Lô Vaccine");
        
        int available = batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity();
        
        // Check if expiring soon
        String expiryWarning = "";
        try {
            Date expiryDate = dateFormat.parse(batch.getExpiryDate());
            if (expiryDate != null && expiryDate.before(new Date())) {
                expiryWarning = "\n⚠️ ĐÃ HẾT HẠN!";
            } else {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_YEAR, 30);
                if (expiryDate != null && expiryDate.before(cal.getTime())) {
                    expiryWarning = "\n⚠️ Sắp hết hạn!";
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        
        String details = "Mã lô: " + batch.getBatchNumber() + "\n" +
                        "Tổng số: " + batch.getQuantity() + "\n" +
                        "Đã sử dụng: " + batch.getUsedQuantity() + "\n" +
                        "Hao hụt: " + batch.getWastedQuantity() + "\n" +
                        "Còn lại: " + available + "\n" +
                        "Ngày nhận: " + batch.getReceivedDate() + "\n" +
                        "Hạn sử dụng: " + batch.getExpiryDate() + expiryWarning;
        
        builder.setMessage(details);
        builder.setPositiveButton("Đóng", null);
        builder.setNeutralButton("Cập nhật", (dialog, which) -> {
            showUpdateBatchDialog(batch);
        });
        builder.setNegativeButton("Xóa", (dialog, which) -> {
            showDeleteConfirmation(batch);
        });
        builder.show();
    }
    
    private void showAddBatchDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_batch, null);
        
        EditText etVaccineId = dialogView.findViewById(R.id.etVaccineId);
        EditText etBatchNumber = dialogView.findViewById(R.id.etBatchNumber);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        EditText etReceivedDate = dialogView.findViewById(R.id.etReceivedDate);
        EditText etExpiryDate = dialogView.findViewById(R.id.etExpiryDate);
        
        // Set default dates
        String today = dateFormat.format(new Date());
        etReceivedDate.setText(today);
        
        // Date pickers
        etReceivedDate.setOnClickListener(v -> showDatePicker(etReceivedDate));
        etExpiryDate.setOnClickListener(v -> showDatePicker(etExpiryDate));
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm Lô Vaccine Mới");
        builder.setView(dialogView);
        builder.setPositiveButton("Thêm", null);
        builder.setNegativeButton("Hủy", null);
        
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnAdd.setOnClickListener(v -> {
                String vaccineIdStr = etVaccineId.getText().toString().trim();
                String batchNumber = etBatchNumber.getText().toString().trim();
                String quantityStr = etQuantity.getText().toString().trim();
                String receivedDate = etReceivedDate.getText().toString().trim();
                String expiryDate = etExpiryDate.getText().toString().trim();
                
                if (vaccineIdStr.isEmpty() || batchNumber.isEmpty() || quantityStr.isEmpty() || 
                    receivedDate.isEmpty() || expiryDate.isEmpty()) {
                    Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                int vaccineId = Integer.parseInt(vaccineIdStr);
                int quantity = Integer.parseInt(quantityStr);
                
                VaccineBatch batch = new VaccineBatch(vaccineId, batchNumber, quantity, receivedDate, expiryDate, 1);
                long result = databaseHelper.addVaccineBatch(batch);
                
                if (result > 0) {
                    Toast.makeText(this, "Thêm lô vaccine thành công!", Toast.LENGTH_SHORT).show();
                    loadInventory();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Lỗi khi thêm lô vaccine!", Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dialog.show();
    }
    
    private void showUpdateBatchDialog(VaccineBatch batch) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_update_batch, null);
        
        EditText etUsedQuantity = dialogView.findViewById(R.id.etUsedQuantity);
        EditText etWastedQuantity = dialogView.findViewById(R.id.etWastedQuantity);
        TextView tvBatchInfo = dialogView.findViewById(R.id.tvBatchInfo);
        
        tvBatchInfo.setText("Lô: " + batch.getBatchNumber() + " | Tổng: " + batch.getQuantity());
        etUsedQuantity.setText(String.valueOf(batch.getUsedQuantity()));
        etWastedQuantity.setText(String.valueOf(batch.getWastedQuantity()));
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập Nhật Lô Vaccine");
        builder.setView(dialogView);
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String usedStr = etUsedQuantity.getText().toString().trim();
            String wastedStr = etWastedQuantity.getText().toString().trim();
            
            if (!usedStr.isEmpty() && !wastedStr.isEmpty()) {
                int used = Integer.parseInt(usedStr);
                int wasted = Integer.parseInt(wastedStr);
                
                if (used + wasted > batch.getQuantity()) {
                    Toast.makeText(this, "Tổng số lượng vượt quá tồn kho!", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                batch.setUsedQuantity(used);
                batch.setWastedQuantity(wasted);
                
                int result = databaseHelper.updateVaccineBatch(batch);
                if (result > 0) {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    loadInventory();
                } else {
                    Toast.makeText(this, "Lỗi khi cập nhật!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showDeleteConfirmation(VaccineBatch batch) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc muốn xóa lô vaccine " + batch.getBatchNumber() + "?");
        builder.setPositiveButton("Xóa", (dialog, which) -> {
            int result = databaseHelper.deleteVaccineBatch(batch.getId());
            if (result > 0) {
                Toast.makeText(this, "Xóa thành công!", Toast.LENGTH_SHORT).show();
                loadInventory();
            } else {
                Toast.makeText(this, "Lỗi khi xóa!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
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
        loadInventory();
    }
}

