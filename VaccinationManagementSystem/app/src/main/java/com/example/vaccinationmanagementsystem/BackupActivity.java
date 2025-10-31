package com.example.vaccinationmanagementsystem;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvBackupInfo, tvLastBackup;
    private Button btnBackupNow, btnRestore, btnExportData, btnImportData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadBackupInfo();
        setupClickListeners();
        startAnimations();
    }

    private void initViews() {
        tvBackupInfo = findViewById(R.id.tvBackupInfo);
        tvLastBackup = findViewById(R.id.tvLastBackup);
        btnBackupNow = findViewById(R.id.btnBackupNow);
        btnRestore = findViewById(R.id.btnRestore);
        btnExportData = findViewById(R.id.btnExportData);
        btnImportData = findViewById(R.id.btnImportData);
        
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadBackupInfo() {
        // Thống kê dữ liệu
        int totalUsers = databaseHelper.getAllUsers().size();
        int totalAppointments = 0;
        int totalVaccines = databaseHelper.getAllVaccines().size();
        
        // Đếm appointments
        for (User user : databaseHelper.getAllUsers()) {
            totalAppointments += databaseHelper.getUserAppointments(user.getId()).size();
        }
        
        tvBackupInfo.setText("📊 Thống kê dữ liệu:\n\n" +
                "• Tổng người dùng: " + totalUsers + "\n" +
                "• Tổng lịch hẹn: " + totalAppointments + "\n" +
                "• Tổng vaccine: " + totalVaccines + "\n" +
                "• Kích thước DB: " + getDatabaseSize() + " KB");
        
        tvLastBackup.setText("Lần backup cuối: " + getLastBackupTime());
    }

    private void setupClickListeners() {
        btnBackupNow.setOnClickListener(v -> performBackup());
        btnRestore.setOnClickListener(v -> showRestoreDialog());
        btnExportData.setOnClickListener(v -> exportData());
        btnImportData.setOnClickListener(v -> importData());
    }

    private void performBackup() {
        try {
            // Tạo thư mục backup
            File backupDir = new File(getExternalFilesDir(null), "backup");
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            // Tạo file backup với timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File backupFile = new File(backupDir, "vaccination_backup_" + timestamp + ".db");
            
            // Copy database
            File sourceDb = getDatabasePath("vaccination_management.db");
            if (sourceDb.exists()) {
                copyFile(sourceDb, backupFile);
                
                // Lưu thời gian backup
                saveBackupTime();
                
                Toast.makeText(this, "Backup thành công: " + backupFile.getName(), Toast.LENGTH_LONG).show();
                loadBackupInfo();
            } else {
                Toast.makeText(this, "Không tìm thấy database để backup", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi backup: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showRestoreDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Khôi phục dữ liệu");
        builder.setMessage("Bạn có chắc chắn muốn khôi phục dữ liệu? Tất cả dữ liệu hiện tại sẽ bị ghi đè!");
        
        builder.setPositiveButton("Khôi phục", (dialog, which) -> {
            // Mở file picker để chọn file backup
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "Chọn file backup"), 100);
        });
        
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void exportData() {
        try {
            // Tạo file CSV với dữ liệu users
            File exportDir = new File(getExternalFilesDir(null), "export");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File exportFile = new File(exportDir, "users_export_" + timestamp + ".csv");
            
            StringBuilder csv = new StringBuilder();
            csv.append("ID,Username,Email,Full Name,Phone,Address,Role,Created At\n");
            
            for (User user : databaseHelper.getAllUsers()) {
                csv.append(user.getId()).append(",")
                   .append(user.getUsername()).append(",")
                   .append(user.getEmail()).append(",")
                   .append(user.getFullName()).append(",")
                   .append(user.getPhoneNumber()).append(",")
                   .append(user.getAddress()).append(",")
                   .append(user.getRole()).append(",")
                   .append(user.getCreatedAt()).append("\n");
            }
            
            FileOutputStream fos = new FileOutputStream(exportFile);
            fos.write(csv.toString().getBytes());
            fos.close();
            
            Toast.makeText(this, "Xuất dữ liệu thành công: " + exportFile.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi xuất dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void importData() {
        Toast.makeText(this, "Chức năng import dữ liệu sẽ được phát triển", Toast.LENGTH_SHORT).show();
    }

    private void copyFile(File source, File dest) throws IOException {
        FileChannel sourceChannel = new FileInputStream(source).getChannel();
        FileChannel destChannel = new FileOutputStream(dest).getChannel();
        destChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
        sourceChannel.close();
        destChannel.close();
    }

    private String getDatabaseSize() {
        try {
            File dbFile = getDatabasePath("vaccination_management.db");
            if (dbFile.exists()) {
                return String.valueOf(dbFile.length() / 1024);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0";
    }

    private String getLastBackupTime() {
        // Lấy thời gian backup cuối từ SharedPreferences
        return getSharedPreferences("backup_info", MODE_PRIVATE)
                .getString("last_backup", "Chưa có");
    }

    private void startAnimations() {
        // Animation cho các card info
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        tvBackupInfo.startAnimation(fadeIn);
        
        new Handler().postDelayed(() -> {
            Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            tvLastBackup.startAnimation(slideIn);
        }, 200);
        
        new Handler().postDelayed(() -> {
            Animation bounceIn = AnimationUtils.loadAnimation(this, R.anim.bounce_in);
            btnBackupNow.startAnimation(bounceIn);
        }, 400);
    }

    private void saveBackupTime() {
        String currentTime = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        getSharedPreferences("backup_info", MODE_PRIVATE)
                .edit()
                .putString("last_backup", currentTime)
                .apply();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri selectedFile = data.getData();
            if (selectedFile != null) {
                try {
                    // Copy file backup vào database
                    File sourceFile = new File(selectedFile.getPath());
                    File destFile = getDatabasePath("vaccination_management.db");
                    
                    copyFile(sourceFile, destFile);
                    
                    Toast.makeText(this, "Khôi phục dữ liệu thành công!", Toast.LENGTH_SHORT).show();
                    loadBackupInfo();
                } catch (Exception e) {
                    Toast.makeText(this, "Lỗi khi khôi phục: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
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
