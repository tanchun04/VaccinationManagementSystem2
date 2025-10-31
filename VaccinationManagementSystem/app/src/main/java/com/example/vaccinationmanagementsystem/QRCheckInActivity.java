package com.example.vaccinationmanagementsystem;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class QRCheckInActivity extends AppCompatActivity {
    
    private static final int CAMERA_PERMISSION_CODE = 100;
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextView tvScanResult;
    private TextView tvAppointmentDetails;
    private Button btnScanQR;
    private Button btnCheckIn;
    
    private int scannedAppointmentId = -1;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_check_in);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        initViews();
        checkCameraPermission();
    }
    
    private void initViews() {
        tvScanResult = findViewById(R.id.tvScanResult);
        tvAppointmentDetails = findViewById(R.id.tvAppointmentDetails);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnCheckIn = findViewById(R.id.btnCheckIn);
        
        btnScanQR.setOnClickListener(v -> startQRScanning());
        btnCheckIn.setOnClickListener(v -> performCheckIn());
        
        btnCheckIn.setEnabled(false);
    }
    
    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.CAMERA}, 
                CAMERA_PERMISSION_CODE);
        }
    }
    
    private void startQRScanning() {
        // In real implementation, would use ZXing library or ML Kit
        // For demo, simulate QR scan
        Toast.makeText(this, "Scanning QR Code...", Toast.LENGTH_SHORT).show();
        
        // Simulate successful scan after 1 second
        new android.os.Handler().postDelayed(() -> {
            simulateQRScan();
        }, 1000);
    }
    
    private void simulateQRScan() {
        // Simulate scanned data: "APPOINTMENT:12345:USER:67"
        String qrData = "APPOINTMENT:12345:USER:67";
        processQRData(qrData);
    }
    
    private void processQRData(String qrData) {
        try {
            String[] parts = qrData.split(":");
            if (parts.length >= 4 && "APPOINTMENT".equals(parts[0])) {
                scannedAppointmentId = Integer.parseInt(parts[1]);
                int userId = Integer.parseInt(parts[3]);
                
                // Load appointment details
                // Appointment appointment = databaseHelper.getAppointmentById(scannedAppointmentId);
                
                // Mock appointment data
                tvScanResult.setText("✅ QR Code hợp lệ!");
                tvAppointmentDetails.setText(
                    "📋 Thông tin lịch hẹn:\n\n" +
                    "Mã lịch hẹn: " + scannedAppointmentId + "\n" +
                    "Người dùng ID: " + userId + "\n" +
                    "Vaccine: COVID-19\n" +
                    "Ngày hẹn: 2024-01-15\n" +
                    "Giờ hẹn: 09:00-10:00\n" +
                    "Trạng thái: Đã xác nhận\n\n" +
                    "👉 Nhấn 'Check-in' để xác nhận"
                );
                
                btnCheckIn.setEnabled(true);
                
            } else {
                tvScanResult.setText("❌ QR Code không hợp lệ!");
                tvAppointmentDetails.setText("");
                btnCheckIn.setEnabled(false);
            }
        } catch (Exception e) {
            tvScanResult.setText("❌ Lỗi đọc QR Code: " + e.getMessage());
            btnCheckIn.setEnabled(false);
        }
    }
    
    private void performCheckIn() {
        if (scannedAppointmentId == -1) {
            Toast.makeText(this, "Vui lòng quét QR code trước", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Update appointment status to "checked_in"
        // boolean success = databaseHelper.updateAppointmentStatus(scannedAppointmentId, "checked_in");
        
        // Mock success
        boolean success = true;
        
        if (success) {
            Toast.makeText(this, "✅ Check-in thành công!", Toast.LENGTH_LONG).show();
            
            // Create notification
            // databaseHelper.addNotification(userId, "Check-in thành công", 
            //     "Bạn đã check-in tại trung tâm lúc " + getCurrentTime(), "check_in");
            
            // Reset UI
            tvScanResult.setText("Sẵn sàng quét QR tiếp theo");
            tvAppointmentDetails.setText("");
            btnCheckIn.setEnabled(false);
            scannedAppointmentId = -1;
            
        } else {
            Toast.makeText(this, "❌ Lỗi check-in. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera permission required for QR scanning", Toast.LENGTH_LONG).show();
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


