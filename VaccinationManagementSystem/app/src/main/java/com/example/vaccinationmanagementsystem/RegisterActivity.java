package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etUsername, etEmail, etPhoneNumber, 
                     etDateOfBirth, etAddress, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private Button btnRegister;
    private TextView tvLogin;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupClickListeners();
        databaseHelper = new DatabaseHelper(this);
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etDateOfBirth = findViewById(R.id.etDateOfBirth);
        etAddress = findViewById(R.id.etAddress);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> goToLogin());
        
        // Date picker cho ngày sinh
        etDateOfBirth.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    etDateOfBirth.setText(date);
                }, year, month, day);

        // Giới hạn tuổi từ 0 đến 120
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void attemptRegister() {
        if (!validateInputs()) {
            return;
        }

        // Tạo user object
        User user = new User();
        user.setUsername(etUsername.getText().toString().trim());
        user.setEmail(etEmail.getText().toString().trim());
        user.setPassword(etPassword.getText().toString().trim());
        user.setFullName(etFullName.getText().toString().trim());
        user.setPhoneNumber(etPhoneNumber.getText().toString().trim());
        user.setDateOfBirth(etDateOfBirth.getText().toString().trim());
        user.setAddress(etAddress.getText().toString().trim());
        user.setRole("user");

        // Kiểm tra username/email đã tồn tại
        if (databaseHelper.isUsernameOrEmailExists(user.getUsername(), user.getEmail())) {
            Toast.makeText(this, "Tên đăng nhập hoặc email đã tồn tại!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Đăng ký user
        if (databaseHelper.registerUser(user)) {
            Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
            goToLogin();
        } else {
            Toast.makeText(this, "Đăng ký thất bại! Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Validate họ tên
        String fullName = etFullName.getText().toString().trim();
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Vui lòng nhập họ và tên");
            isValid = false;
        } else if (fullName.length() < 2) {
            etFullName.setError("Họ và tên phải có ít nhất 2 ký tự");
            isValid = false;
        }

        // Validate username
        String username = etUsername.getText().toString().trim();
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Vui lòng nhập tên đăng nhập");
            isValid = false;
        } else if (username.length() < 3) {
            etUsername.setError("Tên đăng nhập phải có ít nhất 3 ký tự");
            isValid = false;
        } else if (!username.matches("^[a-zA-Z0-9_]+$")) {
            etUsername.setError("Tên đăng nhập chỉ được chứa chữ cái, số và dấu gạch dưới");
            isValid = false;
        }

        // Validate email
        String email = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Vui lòng nhập email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email không hợp lệ");
            isValid = false;
        }

        // Validate số điện thoại
        String phone = etPhoneNumber.getText().toString().trim();
        if (!TextUtils.isEmpty(phone)) {
            if (!phone.matches("^[0-9]{10,11}$")) {
                etPhoneNumber.setError("Số điện thoại phải có 10-11 chữ số");
                isValid = false;
            }
        }

        // Validate ngày sinh
        String dateOfBirth = etDateOfBirth.getText().toString().trim();
        if (TextUtils.isEmpty(dateOfBirth)) {
            etDateOfBirth.setError("Vui lòng chọn ngày sinh");
            isValid = false;
        }

        // Validate địa chỉ
        String address = etAddress.getText().toString().trim();
        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Vui lòng nhập địa chỉ");
            isValid = false;
        }

        // Validate mật khẩu
        String password = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Vui lòng nhập mật khẩu");
            isValid = false;
        } else if (password.length() < 6) {
            etPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isValid = false;
        }

        // Validate xác nhận mật khẩu
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            isValid = false;
        }

        // Validate điều khoản
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Vui lòng đồng ý với điều khoản sử dụng", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private void goToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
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

