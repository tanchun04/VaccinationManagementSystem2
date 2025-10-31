package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class WaitingListManagementActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView rvWaitingList;
    private Button btnNotifyNext;
    private TextView tvTotalWaiting;
    private List<WaitingList> waitingList;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiting_list_management);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ admin mới có thể quản lý danh sách chờ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        loadWaitingList();
    }
    
    private void initViews() {
        rvWaitingList = findViewById(R.id.rvWaitingList);
        btnNotifyNext = findViewById(R.id.btnNotifyNext);
        tvTotalWaiting = findViewById(R.id.tvTotalWaiting);
        
        rvWaitingList.setLayoutManager(new LinearLayoutManager(this));
        waitingList = new ArrayList<>();
        
        btnNotifyNext.setOnClickListener(v -> notifyNextInQueue());
    }
    
    private void loadWaitingList() {
        waitingList.clear();
        // waitingList = databaseHelper.getWaitingListByPriority();
        
        // Mock data
        WaitingList wait1 = new WaitingList();
        wait1.setId(1);
        wait1.setUserName("Nguyễn Văn A");
        wait1.setVaccineType("COVID-19");
        wait1.setCenterName("Trung tâm Y tế Quận 1");
        wait1.setPreferredDate("2024-01-20");
        wait1.setPriorityScore(80);  // Elderly + high risk
        wait1.setStatus("waiting");
        waitingList.add(wait1);
        
        WaitingList wait2 = new WaitingList();
        wait2.setId(2);
        wait2.setUserName("Trần Thị B");
        wait2.setVaccineType("COVID-19");
        wait2.setCenterName("Bệnh viện Chợ Rẫy");
        wait2.setPreferredDate("2024-01-21");
        wait2.setPriorityScore(50);  // Elderly
        wait2.setStatus("waiting");
        waitingList.add(wait2);
        
        WaitingList wait3 = new WaitingList();
        wait3.setId(3);
        wait3.setUserName("Lê Văn C");
        wait3.setVaccineType("Cúm mùa");
        wait3.setCenterName("Trung tâm Y tế Quận 1");
        wait3.setPreferredDate("2024-01-22");
        wait3.setPriorityScore(20);  // Healthcare worker
        wait3.setStatus("waiting");
        waitingList.add(wait3);
        
        tvTotalWaiting.setText("Đang chờ: " + waitingList.size() + " người");
        
        // Display priority order
        StringBuilder info = new StringBuilder("📋 Danh sách theo độ ưu tiên:\n\n");
        int index = 1;
        for (WaitingList wait : waitingList) {
            info.append(index++).append(". ")
                .append(wait.getUserName())
                .append(" - Priority: ").append(wait.getPriorityScore())
                .append("\n   Vaccine: ").append(wait.getVaccineType())
                .append("\n   Trung tâm: ").append(wait.getCenterName())
                .append("\n   Ngày mong muốn: ").append(wait.getPreferredDate())
                .append("\n\n");
        }
        
        Toast.makeText(this, "Đã tải " + waitingList.size() + " người đang chờ", Toast.LENGTH_SHORT).show();
    }
    
    private void notifyNextInQueue() {
        if (waitingList.isEmpty()) {
            Toast.makeText(this, "Danh sách chờ trống", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Get top priority person
        WaitingList nextPerson = waitingList.get(0);
        
        // Simulate slot becoming available
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Thông báo người tiếp theo");
        builder.setMessage(
            "Bạn muốn thông báo cho:\n\n" +
            "👤 " + nextPerson.getUserName() + "\n" +
            "💉 Vaccine: " + nextPerson.getVaccineType() + "\n" +
            "🏥 Trung tâm: " + nextPerson.getCenterName() + "\n" +
            "📅 Ngày: " + nextPerson.getPreferredDate() + "\n" +
            "⭐ Priority: " + nextPerson.getPriorityScore() + "\n\n" +
            "Gửi thông báo có slot trống?"
        );
        
        builder.setPositiveButton("Gửi thông báo", (dialog, which) -> {
            // Update status to "notified"
            // databaseHelper.updateWaitingListStatus(nextPerson.getId(), "notified");
            
            // Send notification to user
            // databaseHelper.addNotification(nextPerson.getUserId(), 
            //     "Có slot trống!", 
            //     "Slot tiêm chủng tại " + nextPerson.getCenterName() + " vào ngày " + nextPerson.getPreferredDate(), 
            //     "waiting_list");
            
            Toast.makeText(this, "✅ Đã gửi thông báo đến " + nextPerson.getUserName(), Toast.LENGTH_LONG).show();
            
            // Reload list
            loadWaitingList();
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


