package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CenterManagementActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView rvCenters;
    private Button btnAddCenter;
    private List<VaccinationCenter> centerList;
    private TextView tvTotalCenters;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_center_management);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ admin mới có thể quản lý trung tâm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        loadCenters();
    }
    
    private void initViews() {
        rvCenters = findViewById(R.id.rvCenters);
        btnAddCenter = findViewById(R.id.btnAddCenter);
        tvTotalCenters = findViewById(R.id.tvTotalCenters);
        
        rvCenters.setLayoutManager(new LinearLayoutManager(this));
        centerList = new ArrayList<>();
        
        // Setup adapter
        CenterAdapter adapter = new CenterAdapter(centerList, new CenterAdapter.OnCenterClickListener() {
            @Override
            public void onCenterClick(VaccinationCenter center) {
                showCenterDetails(center);
            }
            
            @Override
            public void onEditClick(VaccinationCenter center) {
                showEditCenterDialog(center);
            }
            
            @Override
            public void onDeleteClick(VaccinationCenter center) {
                deleteCenter(center);
            }
        });
        rvCenters.setAdapter(adapter);
        
        btnAddCenter.setOnClickListener(v -> showAddCenterDialog());
    }
    
    private void loadCenters() {
        try {
            centerList.clear();
            List<VaccinationCenter> centersFromDB = databaseHelper.getAllCenters();
            
            if (centersFromDB != null && !centersFromDB.isEmpty()) {
                centerList.addAll(centersFromDB);
            } else {
                // Add sample data if empty
                addSampleCenters();
            }
            
            if (tvTotalCenters != null) {
                tvTotalCenters.setText("Tổng số trung tâm: " + centerList.size());
            }
            
            CenterAdapter adapter = (CenterAdapter) rvCenters.getAdapter();
            if (adapter != null) {
                adapter.updateData(centerList);
            }
            
            Toast.makeText(this, "Đã tải " + centerList.size() + " trung tâm", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void addSampleCenters() {
        VaccinationCenter center1 = new VaccinationCenter("Trung tâm Y tế Quận 1", 
            "123 Nguyễn Huệ, Quận 1", "Quận 1", "028-1234567", "8:00 - 17:00", 200);
        VaccinationCenter center2 = new VaccinationCenter("Bệnh viện Chợ Rẫy", 
            "201B Nguyễn Chí Thanh, Quận 5", "Quận 5", "028-7654321", "7:00 - 18:00", 500);
        VaccinationCenter center3 = new VaccinationCenter("Trung tâm Y tế Quận 3", 
            "456 Lê Văn Sỹ, Quận 3", "Quận 3", "028-9876543", "8:00 - 16:30", 150);
        
        databaseHelper.addVaccinationCenter(center1);
        databaseHelper.addVaccinationCenter(center2);
        databaseHelper.addVaccinationCenter(center3);
        
        centerList.add(center1);
        centerList.add(center2);
        centerList.add(center3);
    }
    
    private void showCenterDetails(VaccinationCenter center) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("📍 " + center.getName());
        builder.setMessage(
            "Địa chỉ: " + center.getAddress() + "\n" +
            "Quận/Huyện: " + center.getDistrict() + "\n" +
            "Điện thoại: " + center.getPhone() + "\n" +
            "Giờ hoạt động: " + center.getOperatingHours() + "\n" +
            "Công suất: " + center.getDailyCapacity() + " người/ngày\n" +
            "Trạng thái: " + (center.isActive() ? "Đang hoạt động" : "Tạm ngưng")
        );
        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Chỉnh sửa", (dialog, which) -> showEditCenterDialog(center));
        builder.show();
    }
    
    private void showEditCenterDialog(VaccinationCenter center) {
        // Implement edit dialog similar to add dialog
        Toast.makeText(this, "Chức năng chỉnh sửa đang được phát triển", Toast.LENGTH_SHORT).show();
    }
    
    private void deleteCenter(VaccinationCenter center) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc muốn xóa trung tâm \"" + center.getName() + "\"?");
        builder.setPositiveButton("Xóa", (dialog, which) -> {
            // Implement delete from database
            Toast.makeText(this, "Đã xóa trung tâm", Toast.LENGTH_SHORT).show();
            loadCenters();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showAddCenterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(android.R.layout.select_dialog_item, null);
        
        // Create simple input layout programmatically
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        final EditText etName = new EditText(this);
        etName.setHint("Tên trung tâm");
        layout.addView(etName);
        
        final EditText etAddress = new EditText(this);
        etAddress.setHint("Địa chỉ");
        layout.addView(etAddress);
        
        final EditText etDistrict = new EditText(this);
        etDistrict.setHint("Quận/Huyện");
        layout.addView(etDistrict);
        
        final EditText etPhone = new EditText(this);
        etPhone.setHint("Số điện thoại");
        layout.addView(etPhone);
        
        final EditText etHours = new EditText(this);
        etHours.setHint("Giờ hoạt động (VD: 8:00-17:00)");
        layout.addView(etHours);
        
        final EditText etCapacity = new EditText(this);
        etCapacity.setHint("Công suất (người/ngày)");
        etCapacity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etCapacity);
        
        builder.setView(layout);
        builder.setTitle("Thêm Trung Tâm Mới");
        
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String district = etDistrict.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String hours = etHours.getText().toString().trim();
            String capacityStr = etCapacity.getText().toString().trim();
            
            if (name.isEmpty() || address.isEmpty() || district.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            
            int capacity = capacityStr.isEmpty() ? 100 : Integer.parseInt(capacityStr);
            
            VaccinationCenter center = new VaccinationCenter(name, address, district, phone, hours, capacity);
            
            long result = databaseHelper.addVaccinationCenter(center);
            if (result > 0) {
                Toast.makeText(this, "Đã thêm trung tâm thành công!", Toast.LENGTH_SHORT).show();
                loadCenters();
            } else {
                Toast.makeText(this, "Lỗi khi thêm trung tâm", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

