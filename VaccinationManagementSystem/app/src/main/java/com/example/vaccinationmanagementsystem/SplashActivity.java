package com.example.vaccinationmanagementsystem;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView ivLogo;
    private TextView tvAppName;
    private TextView tvSlogan;
    private TextView tvVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        initViews();
        startAnimations();
        
        // Chuyển đến LoginActivity sau 3 giây
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 3000);
    }

    private void initViews() {
        try {
            ivLogo = findViewById(R.id.ivLogo);
            tvAppName = findViewById(R.id.tvAppName);
            tvSlogan = findViewById(R.id.tvSlogan);
            tvVersion = findViewById(R.id.tvVersion);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startAnimations() {
        try {
            // Animation cho logo
            if (ivLogo != null) {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0f, 1f);
                ObjectAnimator alpha = ObjectAnimator.ofFloat(ivLogo, "alpha", 0f, 1f);
                
                AnimatorSet logoAnim = new AnimatorSet();
                logoAnim.playTogether(scaleX, scaleY, alpha);
                logoAnim.setDuration(1000);
                logoAnim.start();
            }

            // Animation cho app name
            new Handler().postDelayed(() -> {
                if (tvAppName != null) {
                    Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_left);
                    tvAppName.startAnimation(slideIn);
                }
            }, 500);

            // Animation cho slogan
            new Handler().postDelayed(() -> {
                if (tvSlogan != null) {
                    Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
                    tvSlogan.startAnimation(slideIn);
                }
            }, 800);

            // Animation cho version
            new Handler().postDelayed(() -> {
                if (tvVersion != null) {
                    Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
                    tvVersion.startAnimation(fadeIn);
                }
            }, 1100);

            // Pulse animation cho logo
            new Handler().postDelayed(() -> {
                if (ivLogo != null) {
                    Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
                    ivLogo.startAnimation(pulse);
                }
            }, 1500);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
