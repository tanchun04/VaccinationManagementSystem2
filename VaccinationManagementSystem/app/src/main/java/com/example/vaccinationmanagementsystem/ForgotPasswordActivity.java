package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etResetCode, etNewPassword, etConfirmNewPassword;
    private Button btnSendResetCode, btnResetPassword;
    private TextView tvBackToLogin;
    private DatabaseHelper databaseHelper;
    private String currentEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();
        setupClickListeners();
        databaseHelper = new DatabaseHelper(this);
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etResetCode = findViewById(R.id.etResetCode);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSendResetCode = findViewById(R.id.btnSendResetCode);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
    }

    private void setupClickListeners() {
        btnSendResetCode.setOnClickListener(v -> sendResetCode());
        btnResetPassword.setOnClickListener(v -> resetPassword());
        tvBackToLogin.setOnClickListener(v -> goToLogin());
    }

    private void sendResetCode() {
        String email = etEmail.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Vui lòng nhập email");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email không hợp lệ");
            return;
        }

        // Kiểm tra email có tồn tại trong hệ thống
        User user = databaseHelper.findUserByEmail(email);
        if (user == null) {
            Toast.makeText(this, "Email không tồn tại trong hệ thống!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo token reset password
        String resetToken = databaseHelper.createPasswordResetToken(user.getId());
        currentEmail = email;

        // Trong ứng dụng thực tế, bạn sẽ gửi email với token này
        // Ở đây chúng ta sẽ hiển thị token để demo
        Toast.makeText(this, "Mã khôi phục: " + resetToken, Toast.LENGTH_LONG).show();
        
        // Hiển thị thông báo thành công
        Toast.makeText(this, "Mã khôi phục đã được gửi đến email của bạn!", Toast.LENGTH_SHORT).show();
        
        // Focus vào field nhập mã
        etResetCode.requestFocus();
    }

    private void resetPassword() {
        String resetCode = etResetCode.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmNewPassword.getText().toString().trim();

        // Validate inputs
        if (!validateResetInputs(resetCode, newPassword, confirmPassword)) {
            return;
        }

        // Kiểm tra token có hợp lệ
        if (!databaseHelper.isValidResetToken(resetCode)) {
            Toast.makeText(this, "Mã khôi phục không hợp lệ hoặc đã hết hạn!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reset password
        if (databaseHelper.resetPassword(resetCode, newPassword)) {
            Toast.makeText(this, "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
            goToLogin();
        } else {
            Toast.makeText(this, "Đặt lại mật khẩu thất bại! Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateResetInputs(String resetCode, String newPassword, String confirmPassword) {
        boolean isValid = true;

        // Validate reset code
        if (TextUtils.isEmpty(resetCode)) {
            etResetCode.setError("Vui lòng nhập mã khôi phục");
            isValid = false;
        }

        // Validate new password
        if (TextUtils.isEmpty(newPassword)) {
            etNewPassword.setError("Vui lòng nhập mật khẩu mới");
            isValid = false;
        } else if (newPassword.length() < 6) {
            etNewPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isValid = false;
        }

        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmNewPassword.setError("Vui lòng xác nhận mật khẩu mới");
            isValid = false;
        } else if (!newPassword.equals(confirmPassword)) {
            etConfirmNewPassword.setError("Mật khẩu xác nhận không khớp");
            isValid = false;
        }

        return isValid;
    }

    private void goToLogin() {
        Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

