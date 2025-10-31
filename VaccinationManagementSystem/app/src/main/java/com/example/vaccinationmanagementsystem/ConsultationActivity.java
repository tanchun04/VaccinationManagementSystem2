package com.example.vaccinationmanagementsystem;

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

public class ConsultationActivity extends AppCompatActivity {

    private LinearLayout layoutConsultationList;
    private Button btnNewConsultation, btnSubmitConsultation;
    private EditText etPhoneNumber, etConsultationContent;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Consultation> consultationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultation);

        initViews();
        loadConsultations();
        setupClickListeners();
    }

    private void initViews() {
        layoutConsultationList = findViewById(R.id.layoutConsultationList);
        btnNewConsultation = findViewById(R.id.btnNewConsultation);
        btnSubmitConsultation = findViewById(R.id.btnSubmitConsultation);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etConsultationContent = findViewById(R.id.etConsultationContent);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        consultationList = new ArrayList<>();
    }

    private void loadConsultations() {
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Load user's phone number
                etPhoneNumber.setText(currentUser.getPhoneNumber());
                
                // Create sample consultations
                createSampleConsultations();
                displayConsultations();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải tư vấn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createSampleConsultations() {
        consultationList.clear();
        
        // Sample consultations
        consultationList.add(new Consultation("Tư vấn về vaccine COVID-19", 
            "Tôi muốn hỏi về tác dụng phụ của vaccine COVID-19", 
            "2024-01-15", "Đã trả lời", "Bác sĩ Nguyễn Văn A"));
        consultationList.add(new Consultation("Lịch tiêm chủng cho trẻ em", 
            "Con tôi 2 tuổi, cần tiêm những vaccine gì?", 
            "2024-01-10", "Đang xử lý", "Bác sĩ Trần Thị B"));
        consultationList.add(new Consultation("Phản ứng sau tiêm", 
            "Sau khi tiêm vaccine, tôi bị sốt nhẹ có bình thường không?", 
            "2024-01-08", "Đã trả lời", "Bác sĩ Lê Văn C"));
    }

    private void displayConsultations() {
        layoutConsultationList.removeAllViews();
        
        for (int i = 0; i < consultationList.size(); i++) {
            Consultation consultation = consultationList.get(i);
            View consultationView = createConsultationView(consultation, i);
            layoutConsultationList.addView(consultationView);
        }
    }

    private View createConsultationView(Consultation consultation, int position) {
        View view = getLayoutInflater().inflate(R.layout.item_consultation, null);
        
        TextView tvTitle = view.findViewById(R.id.tvConsultationTitle);
        TextView tvContent = view.findViewById(R.id.tvConsultationContent);
        TextView tvDate = view.findViewById(R.id.tvConsultationDate);
        TextView tvStatus = view.findViewById(R.id.tvConsultationStatus);
        TextView tvDoctor = view.findViewById(R.id.tvConsultationDoctor);
        Button btnViewDetails = view.findViewById(R.id.btnViewDetails);
        
        tvTitle.setText("💬 " + consultation.getTitle());
        tvContent.setText(consultation.getContent());
        tvDate.setText("📅 " + consultation.getDate());
        tvDoctor.setText("👨‍⚕️ " + consultation.getDoctor());
        
        // Set status with color
        String status = consultation.getStatus();
        tvStatus.setText("📊 " + status);
        
        int statusColor;
        switch (status) {
            case "Đã trả lời":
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
        
        btnViewDetails.setOnClickListener(v -> showConsultationDetails(consultation));
        
        return view;
    }

    private void showConsultationDetails(Consultation consultation) {
        String details = "💬 Chi tiết tư vấn\n\n" +
                "📋 Tiêu đề: " + consultation.getTitle() + "\n" +
                "📝 Nội dung: " + consultation.getContent() + "\n" +
                "📅 Ngày gửi: " + consultation.getDate() + "\n" +
                "👨‍⚕️ Bác sĩ: " + consultation.getDoctor() + "\n" +
                "📊 Trạng thái: " + consultation.getStatus() + "\n\n" +
                "💡 Phản hồi từ bác sĩ:\n" +
                "Cảm ơn bạn đã gửi câu hỏi. Chúng tôi sẽ trả lời trong thời gian sớm nhất.";
        
        Toast.makeText(this, details, Toast.LENGTH_LONG).show();
    }

    private void setupClickListeners() {
        btnNewConsultation.setOnClickListener(v -> showNewConsultationForm());
        btnSubmitConsultation.setOnClickListener(v -> submitConsultation());
    }

    private void showNewConsultationForm() {
        // Show the consultation form
        findViewById(R.id.layoutConsultationForm).setVisibility(View.VISIBLE);
        btnNewConsultation.setVisibility(View.GONE);
    }

    private void submitConsultation() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String content = etConsultationContent.getText().toString().trim();
        
        if (phoneNumber.isEmpty()) {
            etPhoneNumber.setError("Vui lòng nhập số điện thoại");
            return;
        }
        
        if (content.isEmpty()) {
            etConsultationContent.setError("Vui lòng nhập nội dung tư vấn");
            return;
        }
        
        try {
            // Create new consultation
            Consultation newConsultation = new Consultation(
                "Tư vấn mới",
                content,
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()),
                "Chờ phản hồi",
                "Chưa phân công"
            );
            
            consultationList.add(0, newConsultation); // Add to top
            displayConsultations();
            
            // Hide form and show success message
            findViewById(R.id.layoutConsultationForm).setVisibility(View.GONE);
            btnNewConsultation.setVisibility(View.VISIBLE);
            etConsultationContent.setText("");
            
            Toast.makeText(this, "✅ Gửi đơn tư vấn thành công!\nVui lòng đợi phản hồi từ bác sĩ", 
                Toast.LENGTH_LONG).show();
            
            // Add notification
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                Notification notification = new Notification();
                notification.setUserId(currentUser.getId());
                notification.setTitle("Tư vấn sức khỏe");
                notification.setMessage("Đơn tư vấn của bạn đã được gửi thành công. Vui lòng đợi phản hồi.");
                notification.setType("consultation");
                notification.setRead(false);
                notification.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                    Locale.getDefault()).format(new Date()));
                databaseHelper.addNotification(notification);
            }
            
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi gửi tư vấn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Inner class for Consultation
    public static class Consultation {
        private String title;
        private String content;
        private String date;
        private String status;
        private String doctor;

        public Consultation(String title, String content, String date, String status, String doctor) {
            this.title = title;
            this.content = content;
            this.date = date;
            this.status = status;
            this.doctor = doctor;
        }

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getDoctor() { return doctor; }
        public void setDoctor(String doctor) { this.doctor = doctor; }
    }
}