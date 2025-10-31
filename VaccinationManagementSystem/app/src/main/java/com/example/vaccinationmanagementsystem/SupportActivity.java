package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SupportActivity extends AppCompatActivity {

    private LinearLayout layoutSupportList;
    private Button btnCallHotline, btnSendEmail, btnSubmitSupport;
    private EditText etSupportSubject, etSupportMessage;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<SupportTicket> supportList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);

        initViews();
        loadSupportTickets();
        setupClickListeners();
    }

    private void initViews() {
        layoutSupportList = findViewById(R.id.layoutSupportList);
        btnCallHotline = findViewById(R.id.btnCallHotline);
        btnSendEmail = findViewById(R.id.btnSendEmail);
        btnSubmitSupport = findViewById(R.id.btnSubmitSupport);
        etSupportSubject = findViewById(R.id.etSupportSubject);
        etSupportMessage = findViewById(R.id.etSupportMessage);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        supportList = new ArrayList<>();
    }

    private void loadSupportTickets() {
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Tạo danh sách ticket hỗ trợ mẫu
                createSampleSupportTickets();
                displaySupportTickets();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải hỗ trợ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createSampleSupportTickets() {
        supportList.clear();
        
        // Sample support tickets
        supportList.add(new SupportTicket("Không thể đặt lịch", "Tôi không thể đặt lịch tiêm", 
            "Đã xử lý", "2024-01-15", "Hệ thống đã được khắc phục"));
        supportList.add(new SupportTicket("Quên mật khẩu", "Tôi quên mật khẩu đăng nhập", 
            "Đang xử lý", "2024-01-14", "Đã gửi email reset mật khẩu"));
        supportList.add(new SupportTicket("Lỗi thông báo", "Không nhận được thông báo", 
            "Chờ phản hồi", "2024-01-13", ""));
    }

    private void displaySupportTickets() {
        layoutSupportList.removeAllViews();
        
        for (SupportTicket ticket : supportList) {
            View ticketView = createSupportTicketView(ticket);
            layoutSupportList.addView(ticketView);
        }
    }

    private View createSupportTicketView(SupportTicket ticket) {
        View view = getLayoutInflater().inflate(R.layout.item_support_ticket, null);
        
        TextView tvSubject = view.findViewById(R.id.tvSupportSubject);
        TextView tvMessage = view.findViewById(R.id.tvSupportMessage);
        TextView tvStatus = view.findViewById(R.id.tvSupportStatus);
        TextView tvDate = view.findViewById(R.id.tvSupportDate);
        TextView tvResponse = view.findViewById(R.id.tvSupportResponse);
        
        tvSubject.setText("📋 " + ticket.getSubject());
        tvMessage.setText(ticket.getMessage());
        tvDate.setText("📅 " + ticket.getDate());
        
        // Set status with color
        String status = ticket.getStatus();
        tvStatus.setText("📊 " + status);
        
        int statusColor;
        switch (status) {
            case "Đã xử lý":
                statusColor = 0xFF4CAF50; // Green
                break;
            case "Đang xử lý":
                statusColor = 0xFFFF9800; // Orange
                break;
            case "Chờ phản hồi":
                statusColor = 0xFF2196F3; // Blue
                break;
            default:
                statusColor = 0xFF757575; // Gray
                break;
        }
        tvStatus.setTextColor(statusColor);
        
        if (!ticket.getResponse().isEmpty()) {
            tvResponse.setText("💬 Phản hồi: " + ticket.getResponse());
            tvResponse.setVisibility(View.VISIBLE);
        } else {
            tvResponse.setVisibility(View.GONE);
        }
        
        return view;
    }

    private void setupClickListeners() {
        btnCallHotline.setOnClickListener(v -> callHotline());
        btnSendEmail.setOnClickListener(v -> sendEmail());
        btnSubmitSupport.setOnClickListener(v -> submitSupportTicket());
    }

    private void callHotline() {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:1900xxxx"));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Không thể thực hiện cuộc gọi", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendEmail() {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@vaccination.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Hỗ trợ từ ứng dụng tiêm chủng");
            startActivity(Intent.createChooser(intent, "Chọn ứng dụng email"));
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở ứng dụng email", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitSupportTicket() {
        String subject = etSupportSubject.getText().toString().trim();
        String message = etSupportMessage.getText().toString().trim();
        
        if (subject.isEmpty()) {
            etSupportSubject.setError("Vui lòng nhập tiêu đề");
            return;
        }
        
        if (message.isEmpty()) {
            etSupportMessage.setError("Vui lòng nhập nội dung");
            return;
        }
        
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Create new support ticket
                SupportTicket newTicket = new SupportTicket(
                    subject,
                    message,
                    "Chờ phản hồi",
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()),
                    ""
                );
                
                supportList.add(0, newTicket); // Add to top
                displaySupportTickets();
                
                // Clear form
                etSupportSubject.setText("");
                etSupportMessage.setText("");
                
                Toast.makeText(this, "✅ Gửi yêu cầu hỗ trợ thành công!\nChúng tôi sẽ phản hồi trong thời gian sớm nhất", 
                    Toast.LENGTH_LONG).show();
                
                // Add notification
                Notification notification = new Notification();
                notification.setUserId(currentUser.getId());
                notification.setTitle("Hỗ trợ khách hàng");
                notification.setMessage("Yêu cầu hỗ trợ của bạn đã được gửi thành công. Chúng tôi sẽ liên hệ lại sớm nhất có thể.");
                notification.setType("support");
                notification.setRead(false);
                notification.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                    Locale.getDefault()).format(new Date()));
                databaseHelper.addNotification(notification);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi gửi yêu cầu hỗ trợ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Inner class for SupportTicket
    public static class SupportTicket {
        private String subject;
        private String message;
        private String status;
        private String date;
        private String response;

        public SupportTicket(String subject, String message, String status, String date, String response) {
            this.subject = subject;
            this.message = message;
            this.status = status;
            this.date = date;
            this.response = response;
        }

        // Getters
        public String getSubject() { return subject; }
        public String getMessage() { return message; }
        public String getStatus() { return status; }
        public String getDate() { return date; }
        public String getResponse() { return response; }
    }
}