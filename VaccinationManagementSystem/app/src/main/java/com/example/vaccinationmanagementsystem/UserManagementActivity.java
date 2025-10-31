package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity {

    private TextView tvUserList;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadUserList();
    }

    private void initViews() {
        tvUserList = findViewById(R.id.tvUserList);
        databaseHelper = new DatabaseHelper(this);
    }

    private void loadUserList() {
        try {
            List<User> allUsers = databaseHelper.getAllUsers();
            StringBuilder userInfo = new StringBuilder();
            
            userInfo.append("👥 Danh sách người dùng:\n\n");
            
            for (User user : allUsers) {
                userInfo.append("• ").append(user.getFullName())
                        .append(" (").append(user.getUsername()).append(")\n")
                        .append("  Email: ").append(user.getEmail()).append("\n")
                        .append("  Vai trò: ").append(user.getRole()).append("\n")
                        .append("  Ngày tạo: ").append(user.getCreatedAt()).append("\n\n");
            }
            
            tvUserList.setText(userInfo.toString());
            
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải danh sách người dùng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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



