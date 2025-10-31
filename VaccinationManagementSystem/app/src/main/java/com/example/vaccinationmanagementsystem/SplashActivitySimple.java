package com.example.vaccinationmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivitySimple extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_simple);
        
        // Chuyển đến LoginActivity sau 2 giây
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivitySimple.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 2000);
    }
}



