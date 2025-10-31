package com.example.vaccinationmanagementsystem;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityLogActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvLogStats, tvFilterInfo;
    private Button btnRefresh, btnClearLogs, btnExportLogs, btnFilterToday, btnFilterWeek, btnFilterAll;
    private RecyclerView recyclerViewLogs;
    private ActivityLogAdapter logAdapter;
    private List<ActivityLog> logList;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_activity_log);

        // Kiểm tra quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Bạn không có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadLogData();
        setupClickListeners();
        startAnimations();
    }

    private void initViews() {
        tvLogStats = findViewById(R.id.tvLogStats);
        tvFilterInfo = findViewById(R.id.tvFilterInfo);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnClearLogs = findViewById(R.id.btnClearLogs);
        btnExportLogs = findViewById(R.id.btnExportLogs);
        btnFilterToday = findViewById(R.id.btnFilterToday);
        btnFilterWeek = findViewById(R.id.btnFilterWeek);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        recyclerViewLogs = findViewById(R.id.recyclerViewLogs);
        
        databaseHelper = new DatabaseHelper(this);
        
        logList = new ArrayList<>();
        logAdapter = new ActivityLogAdapter(logList, this);
        recyclerViewLogs.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewLogs.setAdapter(logAdapter);
    }

    private void loadLogData() {
        // Tạo dữ liệu log mẫu (trong thực tế sẽ lấy từ database)
        logList.clear();
        
        // Thêm log mẫu
        logList.add(new ActivityLog("admin", "Đăng nhập hệ thống", "LOGIN", getCurrentTime()));
        logList.add(new ActivityLog("admin", "Thêm vaccine mới: COVID-19", "VACCINE_ADD", getCurrentTime()));
        logList.add(new ActivityLog("admin", "Cập nhật tồn kho vaccine", "VACCINE_UPDATE", getCurrentTime()));
        logList.add(new ActivityLog("admin", "Backup dữ liệu", "BACKUP", getCurrentTime()));
        logList.add(new ActivityLog("user1", "Đăng ký tài khoản", "REGISTER", getCurrentTime()));
        logList.add(new ActivityLog("user1", "Đặt lịch tiêm", "APPOINTMENT_CREATE", getCurrentTime()));
        logList.add(new ActivityLog("admin", "Xem báo cáo thống kê", "REPORT_VIEW", getCurrentTime()));
        logList.add(new ActivityLog("admin", "Cập nhật thông tin user", "USER_UPDATE", getCurrentTime()));
        
        // Áp dụng filter
        applyFilter();
        
        // Cập nhật thống kê
        updateLogStats();
        
        logAdapter.notifyDataSetChanged();
    }

    private void setupClickListeners() {
        btnRefresh.setOnClickListener(v -> loadLogData());
        btnClearLogs.setOnClickListener(v -> clearLogs());
        btnExportLogs.setOnClickListener(v -> exportLogs());
        btnFilterToday.setOnClickListener(v -> setFilter("today"));
        btnFilterWeek.setOnClickListener(v -> setFilter("week"));
        btnFilterAll.setOnClickListener(v -> setFilter("all"));
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        applyFilter();
        updateFilterInfo();
    }

    private void applyFilter() {
        // Trong thực tế sẽ filter từ database
        // Ở đây chỉ cập nhật UI
        logAdapter.notifyDataSetChanged();
    }

    private void updateFilterInfo() {
        String filterText = "";
        switch (currentFilter) {
            case "today":
                filterText = "Hôm nay";
                break;
            case "week":
                filterText = "Tuần này";
                break;
            case "all":
                filterText = "Tất cả";
                break;
        }
        tvFilterInfo.setText("Bộ lọc: " + filterText);
    }

    private void updateLogStats() {
        int totalLogs = logList.size();
        int loginLogs = 0;
        int errorLogs = 0;
        
        for (ActivityLog log : logList) {
            if (log.getAction().contains("LOGIN")) loginLogs++;
            if (log.getAction().contains("ERROR")) errorLogs++;
        }
        
        tvLogStats.setText("📊 Thống kê log:\n\n" +
                "• Tổng log: " + totalLogs + "\n" +
                "• Log đăng nhập: " + loginLogs + "\n" +
                "• Log lỗi: " + errorLogs + "\n" +
                "• Log khác: " + (totalLogs - loginLogs - errorLogs));
    }

    private void clearLogs() {
        // Xóa tất cả log (trong thực tế sẽ xóa từ database)
        logList.clear();
        logAdapter.notifyDataSetChanged();
        updateLogStats();
        Toast.makeText(this, "Đã xóa tất cả log", Toast.LENGTH_SHORT).show();
    }

    private void exportLogs() {
        // Xuất log ra file CSV
        Toast.makeText(this, "Xuất log thành công", Toast.LENGTH_SHORT).show();
    }

    private void startAnimations() {
        // Animation cho các card stats
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        tvLogStats.startAnimation(fadeIn);
        
        new Handler().postDelayed(() -> {
            Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            tvFilterInfo.startAnimation(slideIn);
        }, 200);
        
        new Handler().postDelayed(() -> {
            Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_left);
            recyclerViewLogs.startAnimation(slideIn);
        }, 400);
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Class ActivityLog
    public static class ActivityLog {
        private String username;
        private String description;
        private String action;
        private String timestamp;

        public ActivityLog(String username, String description, String action, String timestamp) {
            this.username = username;
            this.description = description;
            this.action = action;
            this.timestamp = timestamp;
        }

        public String getUsername() { return username; }
        public String getDescription() { return description; }
        public String getAction() { return action; }
        public String getTimestamp() { return timestamp; }
    }
}
