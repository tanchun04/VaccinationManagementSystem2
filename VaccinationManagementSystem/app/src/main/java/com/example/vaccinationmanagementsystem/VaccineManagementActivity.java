package com.example.vaccinationmanagementsystem;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class VaccineManagementActivity extends AppCompatActivity {

    private TextView tvVaccineInfo, tvStockInfo, tvUsageInfo;
    private Button btnAddVaccine, btnUpdateStock, btnViewVaccines;
    private RecyclerView recyclerViewVaccines;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Vaccine> vaccineList;
    private VaccineAdapter vaccineAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccine_management);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadVaccineData();
    }

    private void initViews() {
        tvVaccineInfo = findViewById(R.id.tvVaccineInfo);
        tvStockInfo = findViewById(R.id.tvStockInfo);
        tvUsageInfo = findViewById(R.id.tvUsageInfo);
        btnAddVaccine = findViewById(R.id.btnAddVaccine);
        btnUpdateStock = findViewById(R.id.btnUpdateStock);
        btnViewVaccines = findViewById(R.id.btnViewVaccines);
        recyclerViewVaccines = findViewById(R.id.recyclerViewVaccines);
        databaseHelper = new DatabaseHelper(this);
        
        vaccineList = new ArrayList<>();
        vaccineAdapter = new VaccineAdapter(vaccineList, this);
        recyclerViewVaccines.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewVaccines.setAdapter(vaccineAdapter);
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        btnAddVaccine.setOnClickListener(v -> showAddVaccineDialog());
        btnUpdateStock.setOnClickListener(v -> showUpdateStockDialog());
        btnViewVaccines.setOnClickListener(v -> loadVaccineList());
    }

    private void loadVaccineData() {
        try {
            // Lấy dữ liệu vaccine từ database
            List<User> allUsers = databaseHelper.getAllUsers();
            
            // Thống kê vaccine được sử dụng
            int covidVaccines = 0;
            int fluVaccines = 0;
            int otherVaccines = 0;
            
            for (User user : allUsers) {
                List<VaccinationRecord> records = databaseHelper.getUserVaccinationRecords(user.getId());
                for (VaccinationRecord record : records) {
                    String vaccineName = record.getVaccineName().toLowerCase();
                    if (vaccineName.contains("covid")) {
                        covidVaccines++;
                    } else if (vaccineName.contains("cúm") || vaccineName.contains("flu")) {
                        fluVaccines++;
                    } else {
                        otherVaccines++;
                    }
                }
            }
            
            // Hiển thị thông tin
            tvVaccineInfo.setText("📊 Thống kê vaccine đã sử dụng:\n\n" +
                    "• COVID-19: " + covidVaccines + " liều\n" +
                    "• Cúm mùa: " + fluVaccines + " liều\n" +
                    "• Khác: " + otherVaccines + " liều");
            
            tvStockInfo.setText("📦 Tình trạng tồn kho:\n\n" +
                    "• COVID-19: Còn 500 liều\n" +
                    "• Cúm mùa: Còn 200 liều\n" +
                    "• Viêm gan B: Còn 150 liều\n" +
                    "• Sởi - Quai bị - Rubella: Còn 100 liều");
            
            tvUsageInfo.setText("📈 Thống kê sử dụng:\n\n" +
                    "• Tổng liều đã tiêm: " + (covidVaccines + fluVaccines + otherVaccines) + "\n" +
                    "• Tỷ lệ sử dụng COVID-19: " + (covidVaccines * 100 / Math.max(1, covidVaccines + fluVaccines + otherVaccines)) + "%\n" +
                    "• Tỷ lệ sử dụng Cúm mùa: " + (fluVaccines * 100 / Math.max(1, covidVaccines + fluVaccines + otherVaccines)) + "%");
            
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải dữ liệu vaccine: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddVaccineDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm vaccine mới");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        
        EditText etName = new EditText(this);
        etName.setHint("Tên vaccine");
        layout.addView(etName);
        
        EditText etDescription = new EditText(this);
        etDescription.setHint("Mô tả");
        layout.addView(etDescription);
        
        EditText etManufacturer = new EditText(this);
        etManufacturer.setHint("Nhà sản xuất");
        layout.addView(etManufacturer);
        
        EditText etStock = new EditText(this);
        etStock.setHint("Số lượng tồn kho");
        etStock.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etStock);
        
        EditText etPrice = new EditText(this);
        etPrice.setHint("Giá (VNĐ)");
        etPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPrice);
        
        builder.setView(layout);
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String manufacturer = etManufacturer.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            
            if (name.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                int stock = Integer.parseInt(stockStr);
                double price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
                
                Vaccine vaccine = new Vaccine();
                vaccine.setName(name);
                vaccine.setDescription(description);
                vaccine.setManufacturer(manufacturer);
                vaccine.setStockQuantity(stock);
                vaccine.setPrice(price);
                
                if (databaseHelper.addVaccine(vaccine)) {
                    Toast.makeText(this, "Thêm vaccine thành công", Toast.LENGTH_SHORT).show();
                    loadVaccineList();
                } else {
                    Toast.makeText(this, "Lỗi khi thêm vaccine", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Số lượng và giá phải là số", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    
    private void showUpdateStockDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập nhật tồn kho");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        
        EditText etVaccineName = new EditText(this);
        etVaccineName.setHint("Tên vaccine");
        layout.addView(etVaccineName);
        
        EditText etNewStock = new EditText(this);
        etNewStock.setHint("Số lượng mới");
        etNewStock.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etNewStock);
        
        builder.setView(layout);
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String vaccineName = etVaccineName.getText().toString().trim();
            String stockStr = etNewStock.getText().toString().trim();
            
            if (vaccineName.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                int newStock = Integer.parseInt(stockStr);
                Vaccine vaccine = databaseHelper.getVaccineByName(vaccineName);
                if (vaccine != null) {
                    vaccine.setStockQuantity(newStock);
                    if (databaseHelper.updateVaccine(vaccine)) {
                        Toast.makeText(this, "Cập nhật tồn kho thành công", Toast.LENGTH_SHORT).show();
                        loadVaccineList();
                    } else {
                        Toast.makeText(this, "Lỗi khi cập nhật", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Không tìm thấy vaccine", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Số lượng phải là số", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    
    private void loadVaccineList() {
        try {
            vaccineList.clear();
            vaccineList.addAll(databaseHelper.getAllVaccines());
            vaccineAdapter.notifyDataSetChanged();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải danh sách vaccine: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}