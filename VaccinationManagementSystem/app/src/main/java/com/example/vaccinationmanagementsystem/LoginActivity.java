package com.example.vaccinationmanagementsystem;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister, btnGuestMode, btnHelp;
    private TextView tvForgotPassword;
    private CheckBox cbRememberMe;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupClickListeners();
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        // Bắt đầu animation
        startAnimations();
        
        // Kiểm tra nếu đã đăng nhập
        checkLoginStatus();
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnGuestMode = findViewById(R.id.btnGuestMode);
        btnHelp = findViewById(R.id.btnHelp);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        btnGuestMode.setOnClickListener(v -> {
            // Chế độ khách - đăng nhập với tài khoản demo
            etUsername.setText("guest");
            etPassword.setText("guest123");
            attemptLogin();
        });

        btnHelp.setOnClickListener(v -> {
            showHelpDialog();
        });
    }

    private void attemptLogin() {
        String usernameOrEmail = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(usernameOrEmail)) {
            etUsername.setError("Vui lòng nhập tên đăng nhập hoặc email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }

        // Thử đăng nhập với database
        User user = databaseHelper.loginUser(usernameOrEmail, password);
        
        if (user != null) {
            // Lưu thông tin đăng nhập
            sessionManager.createLoginSession(user);
            
            // Thêm thông báo chào mừng
            databaseHelper.addNotification(user.getId(), "Chào mừng!", 
                "Chào mừng bạn đến với hệ thống quản lý tiêm chủng!", "welcome");
            
            Toast.makeText(this, "Đăng nhập thành công! Chào mừng " + user.getFullName(), Toast.LENGTH_SHORT).show();
            
            // Redirect based on user role
            Intent intent;
            String role = user.getRole();
            
            if ("admin".equals(role)) {
                // Admin goes to MainActivity with admin features
                intent = new Intent(LoginActivity.this, MainActivity.class);
            } else if ("clinic".equals(role)) {
                // Clinic staff goes to ClinicActivity
                intent = new Intent(LoginActivity.this, ClinicActivity.class);
            } else {
                // Citizens go to MainActivity
                intent = new Intent(LoginActivity.this, MainActivity.class);
            }
            
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Sai tên đăng nhập/email hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkLoginStatus() {
        if (sessionManager.isLoggedIn()) {
            // Nếu đã đăng nhập, chuyển thẳng đến MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void startAnimations() {
        // Animation cho logo
        Animation fadeInUp = AnimationUtils.loadAnimation(this, R.anim.fade_in_up);
        findViewById(R.id.logoIcon).startAnimation(fadeInUp);

        // Animation cho title với delay
        new Handler().postDelayed(() -> {
            Animation slideInLeft = AnimationUtils.loadAnimation(this, R.anim.slide_in_left);
            findViewById(R.id.tvTitle).startAnimation(slideInLeft);
        }, 200);

        // Animation cho card với delay
        new Handler().postDelayed(() -> {
            Animation slideInRight = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            View cardView = (View) findViewById(R.id.btnLogin).getParent();
            cardView.startAnimation(slideInRight);
        }, 400);

        // Animation cho buttons với delay
        new Handler().postDelayed(() -> {
            Animation bounceIn = AnimationUtils.loadAnimation(this, R.anim.bounce_in);
            btnLogin.startAnimation(bounceIn);
        }, 600);

        // Pulse animation cho logo
        new Handler().postDelayed(() -> {
            Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
            findViewById(R.id.logoIcon).startAnimation(pulse);
        }, 1000);
    }

    private void showHelpDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("🆘 Trợ giúp đăng nhập")
                .setMessage("📱 Hướng dẫn sử dụng:\n\n" +
                        "• Nhập tên đăng nhập hoặc email\n" +
                        "• Nhập mật khẩu của bạn\n" +
                        "• Chọn 'Ghi nhớ đăng nhập' để tự động đăng nhập lần sau\n" +
                        "• Bấm 'Dùng thử' để trải nghiệm với tài khoản demo\n" +
                        "• Bấm 'Tạo tài khoản mới' nếu chưa có tài khoản\n\n" +
                        "🔐 Tài khoản demo:\n" +
                        "Username: guest\n" +
                        "Password: guest123")
                .setPositiveButton("Đã hiểu", (dialog, which) -> dialog.dismiss())
                .setNegativeButton("Liên hệ hỗ trợ", (dialog, which) -> {
                    Toast.makeText(this, "📞 Hotline: 1900-xxxx", Toast.LENGTH_LONG).show();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}