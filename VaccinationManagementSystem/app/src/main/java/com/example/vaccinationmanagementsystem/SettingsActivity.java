package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchDarkMode, switchBiometric, switchNotifications, switchAutoBackup;
    private TextView tvVersion, tvStorageUsed, tvLastBackup;
    private CardView cardTheme, cardSecurity, cardNotifications, cardBackup, cardAbout;
    private ThemeManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        setupClickListeners();
        loadSettings();
        
        themeManager = new ThemeManager(this);
    }

    private void initViews() {
        // Switches
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchBiometric = findViewById(R.id.switchBiometric);
        switchNotifications = findViewById(R.id.switchNotifications);
        switchAutoBackup = findViewById(R.id.switchAutoBackup);
        
        // TextViews
        tvVersion = findViewById(R.id.tvVersion);
        tvStorageUsed = findViewById(R.id.tvStorageUsed);
        tvLastBackup = findViewById(R.id.tvLastBackup);
        
        // Cards
        cardTheme = findViewById(R.id.cardTheme);
        cardSecurity = findViewById(R.id.cardSecurity);
        cardNotifications = findViewById(R.id.cardNotifications);
        cardBackup = findViewById(R.id.cardBackup);
        cardAbout = findViewById(R.id.cardAbout);
    }

    private void setupClickListeners() {
        // Dark Mode Switch
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                themeManager.setTheme(ThemeManager.THEME_DARK);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(this, "🌙 Chế độ tối đã được bật", Toast.LENGTH_SHORT).show();
            } else {
                themeManager.setTheme(ThemeManager.THEME_LIGHT);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(this, "☀️ Chế độ sáng đã được bật", Toast.LENGTH_SHORT).show();
            }
        });

        // Biometric Switch
        switchBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "🔐 Xác thực sinh trắc học đã được bật", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "🔓 Xác thực sinh trắc học đã tắt", Toast.LENGTH_SHORT).show();
            }
        });

        // Notifications Switch
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save notification preference
            getSharedPreferences("app_settings", MODE_PRIVATE)
                    .edit()
                    .putBoolean("notifications_enabled", isChecked)
                    .apply();
            
            if (isChecked) {
                Toast.makeText(this, "🔔 Thông báo đã được bật", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "🔕 Thông báo đã được tắt", Toast.LENGTH_SHORT).show();
            }
        });

        // Auto Backup Switch
        switchAutoBackup.setOnCheckedChangeListener((buttonView, isChecked) -> {
            getSharedPreferences("app_settings", MODE_PRIVATE)
                    .edit()
                    .putBoolean("auto_backup_enabled", isChecked)
                    .apply();
            
            if (isChecked) {
                Toast.makeText(this, "💾 Tự động sao lưu đã được bật", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "💾 Tự động sao lưu đã được tắt", Toast.LENGTH_SHORT).show();
            }
        });

        // Card Click Listeners
        cardTheme.setOnClickListener(v -> showThemeOptions());
        cardSecurity.setOnClickListener(v -> showSecurityOptions());
        cardNotifications.setOnClickListener(v -> showNotificationSettings());
        cardBackup.setOnClickListener(v -> showBackupOptions());
        cardAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void loadSettings() {
        // Load current settings
        switchDarkMode.setChecked(themeManager.isDarkMode());
        switchBiometric.setChecked(false);
        
        boolean notificationsEnabled = getSharedPreferences("app_settings", MODE_PRIVATE)
                .getBoolean("notifications_enabled", true);
        switchNotifications.setChecked(notificationsEnabled);
        
        boolean autoBackupEnabled = getSharedPreferences("app_settings", MODE_PRIVATE)
                .getBoolean("auto_backup_enabled", false);
        switchAutoBackup.setChecked(autoBackupEnabled);
        
        // Set version info
        tvVersion.setText("Phiên bản 2.0.1");
        tvStorageUsed.setText("15.2 MB");
        tvLastBackup.setText("Chưa có");
    }

    private void showBiometricSetup() {
        Toast.makeText(this, "🔐 Tính năng xác thực sinh trắc học sẽ được cập nhật trong phiên bản tiếp theo", Toast.LENGTH_LONG).show();
    }

    private void showThemeOptions() {
        // Show theme selection dialog
        Toast.makeText(this, "🎨 Tùy chọn giao diện", Toast.LENGTH_SHORT).show();
    }

    private void showSecurityOptions() {
        // Show security settings
        Toast.makeText(this, "🔒 Tùy chọn bảo mật", Toast.LENGTH_SHORT).show();
    }

    private void showNotificationSettings() {
        // Show notification preferences
        Toast.makeText(this, "🔔 Cài đặt thông báo", Toast.LENGTH_SHORT).show();
    }

    private void showBackupOptions() {
        // Show backup/restore options
        Toast.makeText(this, "💾 Tùy chọn sao lưu", Toast.LENGTH_SHORT).show();
    }

    private void showAboutDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("📱 Về ứng dụng")
                .setMessage("VaccinationPro v2.0.1\n\n" +
                        "Ứng dụng quản lý tiêm chủng thông minh\n" +
                        "Được phát triển bởi Team Dev\n\n" +
                        "© 2024 VaccinationPro\n" +
                        "Tất cả quyền được bảo lưu")
                .setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss())
                .setNeutralButton("Đánh giá", (dialog, which) -> {
                    Toast.makeText(this, "⭐ Cảm ơn bạn đã đánh giá!", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
