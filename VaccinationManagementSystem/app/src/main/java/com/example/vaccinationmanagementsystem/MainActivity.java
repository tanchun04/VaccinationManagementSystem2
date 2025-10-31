package com.example.vaccinationmanagementsystem;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements FeatureAdapter.OnFeatureClickListener {

    private GridView gridViewFeatures;
    private FeatureAdapter featureAdapter;
    private ArrayList<Feature> featureList;
    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;
    private TextView tvWelcome;
    private TextView tvTotalAppointments;
    private TextView tvTotalVaccines;
    private TextView tvUnreadNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Kiểm tra đăng nhập
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        initViews();
        setupUserInfo();
        setupFeatureList();
        setupGridView();
        loadStatistics();
        startAnimations();
    }

    private void initViews() {
        gridViewFeatures = findViewById(R.id.gridViewFeatures);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalAppointments = findViewById(R.id.tvTotalAppointments);
        tvTotalVaccines = findViewById(R.id.tvTotalVaccines);
        tvUnreadNotifications = findViewById(R.id.tvUnreadNotifications);
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupUserInfo() {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            tvWelcome.setText("Xin chào, " + currentUser.getFullName() + "!");
        }
    }

    private void setupFeatureList() {
        featureList = new ArrayList<>();
        boolean isAdmin = sessionManager.isAdmin();

        if (isAdmin) {
            // ========== TÍNH NĂNG MỚI (NEW FEATURES) ==========
            
            featureList.add(new Feature("📋 Quản lý chiến dịch",
                    "Tạo và quản lý chiến dịch tiêm chủng",
                    R.drawable.ic_campaign,
                    "CampaignManagementActivity",
                    R.color.light_purple));

            featureList.add(new Feature("🏥 Quản lý trung tâm",
                    "Quản lý trung tâm tiêm chủng",
                    R.drawable.ic_hospital,
                    "CenterManagementActivity",
                    R.color.light_blue));

            featureList.add(new Feature("💉 Quản lý lô vaccine",
                    "Theo dõi batch, tồn kho, hết hạn",
                    R.drawable.ic_batch,
                    "BatchManagementActivity",
                    R.color.light_green));

            featureList.add(new Feature("⏳ Danh sách chờ",
                    "Quản lý waiting list theo ưu tiên",
                    R.drawable.ic_waiting,
                    "WaitingListManagementActivity",
                    R.color.light_orange));

            featureList.add(new Feature("📊 Analytics nâng cao",
                    "Phân tích chi tiết & dự báo",
                    R.drawable.ic_analytics,
                    "AdvancedAnalyticsActivity",
                    R.color.light_indigo));

            featureList.add(new Feature("📱 QR Check-in",
                    "Quét QR và check-in người dân",
                    R.drawable.ic_qr_scan,
                    "QRCheckInActivity",
                    R.color.light_cyan));

            // ========== TÍNH NĂNG CŨ (EXISTING FEATURES) ==========
            
            featureList.add(new Feature("Quản lý vaccine",
                    "Theo dõi vaccine tồn kho",
                    R.drawable.ic_vaccine,
                    "VaccineManagementActivity",
                    R.color.light_teal));

            featureList.add(new Feature("Thống kê tổng quan",
                    "Xem thống kê toàn hệ thống",
                    R.drawable.ic_statistics,
                    "StatisticsActivity",
                    R.color.light_red));

            featureList.add(new Feature("Quản lý người dùng",
                    "Quản lý tài khoản người dùng",
                    R.drawable.ic_account,
                    "UserManagementActivity",
                    R.color.light_pink));

            featureList.add(new Feature("Quét mã QR",
                    "Quét mã QR định danh",
                    R.drawable.ic_qr_code,
                    "QRScannerActivity",
                    R.color.light_orange));

            featureList.add(new Feature("Cập nhật trạng thái",
                    "Cập nhật trạng thái tiêm",
                    R.drawable.ic_update,
                    "UpdateStatusActivity",
                    R.color.light_cyan));

            featureList.add(new Feature("Thông báo hệ thống",
                    "Gửi thông báo cho người dùng",
                    R.drawable.ic_notification,
                    "NotificationActivity",
                    R.color.light_yellow));

            featureList.add(new Feature("Phân tích nâng cao",
                    "Analytics và insights chi tiết",
                    R.drawable.ic_statistics,
                    "StatisticsActivity",
                    R.color.light_purple));

            featureList.add(new Feature("Cài đặt hệ thống",
                    "Cấu hình và tùy chỉnh",
                    R.drawable.ic_settings,
                    "SettingsActivity",
                    R.color.light_blue));

            featureList.add(new Feature("Báo cáo tiêm chủng",
                    "Xuất báo cáo chi tiết",
                    R.drawable.ic_report,
                    "ReportActivity",
                    R.color.light_blue));

            featureList.add(new Feature("Quản lý lịch hẹn",
                    "Xem và quản lý tất cả lịch hẹn",
                    R.drawable.ic_schedule,
                    "AppointmentManagementActivity",
                    R.color.light_green));

            featureList.add(new Feature("Cấu hình hệ thống",
                    "Thiết lập cấu hình ứng dụng",
                    R.drawable.ic_settings,
                    "SystemSettingsActivity",
                    R.color.light_purple));

            featureList.add(new Feature("Backup dữ liệu",
                    "Sao lưu và khôi phục dữ liệu",
                    R.drawable.ic_backup,
                    "BackupActivity",
                    R.color.light_indigo));

            featureList.add(new Feature("Lịch sử hoạt động",
                    "Xem log hoạt động hệ thống",
                    R.drawable.ic_history,
                    "ActivityLogActivity",
                    R.color.light_teal));

            featureList.add(new Feature("Quản lý tài khoản",
                    "Thông tin tài khoản admin",
                    R.drawable.ic_account,
                    "AccountActivity",
                    R.color.light_pink));

        } else {
            // Tính năng dành cho User thường (12+ chức năng)
            featureList.add(new Feature("Đặt lịch tiêm",
                    "Đặt lịch hẹn tiêm chủng",
                    R.drawable.ic_schedule,
                    "ScheduleActivity",
                    R.color.light_blue));

            featureList.add(new Feature("Lịch hẹn của tôi",
                    "Xem và quản lý lịch hẹn",
                    R.drawable.ic_calendar,
                    "AppointmentActivity",
                    R.color.light_indigo));

            featureList.add(new Feature("Hồ sơ tiêm chủng",
                    "Xem lịch sử tiêm chủng",
                    R.drawable.ic_certificate,
                    "CertificateActivity",
                    R.color.light_green));

            featureList.add(new Feature("Khảo sát sau tiêm",
                    "Khảo sát phản ứng sau tiêm",
                    R.drawable.ic_survey,
                    "SurveyActivity",
                    R.color.light_purple));

            featureList.add(new Feature("Thông báo của tôi",
                    "Xem thông báo cá nhân",
                    R.drawable.ic_notification,
                    "NotificationActivity",
                    R.color.light_yellow));

            featureList.add(new Feature("Tìm kiếm vaccine",
                    "Tìm kiếm thông tin vaccine",
                    R.drawable.ic_search,
                    "VaccineSearchActivity",
                    R.color.light_teal));

            featureList.add(new Feature("Lịch tiêm chủng",
                    "Xem lịch tiêm chủng theo độ tuổi",
                    R.drawable.ic_calendar_today,
                    "VaccinationScheduleActivity",
                    R.color.light_red));

            featureList.add(new Feature("Nhắc nhở tiêm",
                    "Thiết lập nhắc nhở tiêm chủng",
                    R.drawable.ic_reminder,
                    "ReminderActivity",
                    R.color.light_orange));

            featureList.add(new Feature("Tư vấn sức khỏe",
                    "Hỏi đáp về tiêm chủng",
                    R.drawable.ic_consultation,
                    "ConsultationActivity",
                    R.color.light_cyan));

            featureList.add(new Feature("Đánh giá dịch vụ",
                    "Đánh giá chất lượng dịch vụ",
                    R.drawable.ic_rating,
                    "RatingActivity",
                    R.color.light_pink));

            featureList.add(new Feature("Liên hệ hỗ trợ",
                    "Liên hệ với bộ phận hỗ trợ",
                    R.drawable.ic_support,
                    "SupportActivity",
                    R.color.light_blue));

            featureList.add(new Feature("Quản lý tài khoản",
                    "Quản lý thông tin cá nhân",
                    R.drawable.ic_account,
                    "AccountActivity",
                    R.color.light_pink));
        }
    }

    private void setupGridView() {
        // Khởi tạo adapter với listener
        featureAdapter = new FeatureAdapter(this, featureList, this);
        gridViewFeatures.setAdapter(featureAdapter);
    }

    @Override
    public void onFeatureClick(Feature feature) {
        // Xử lý khi người dùng click vào feature
        handleFeatureNavigation(feature);
    }

    private void handleFeatureNavigation(Feature feature) {
        String featureName = feature.getName();

        switch (featureName) {
            // Chức năng cơ bản
            case "Đặt lịch tiêm":
                Intent scheduleIntent = new Intent(this, ScheduleActivity.class);
                startActivity(scheduleIntent);
                break;

            case "Lịch hẹn của tôi":
            case "Quản lý lịch hẹn":
                Intent appointmentIntent = new Intent(this, AppointmentActivity.class);
                startActivity(appointmentIntent);
                break;

            case "Hồ sơ tiêm chủng":
                Intent certificateIntent = new Intent(this, CertificateActivity.class);
                startActivity(certificateIntent);
                break;

            case "Khảo sát sau tiêm":
                Intent surveyIntent = new Intent(this, SurveyActivity.class);
                startActivity(surveyIntent);
                break;

            case "Thông báo của tôi":
            case "Thông báo hệ thống":
                Intent notificationIntent = new Intent(this, NotificationActivity.class);
                startActivity(notificationIntent);
                break;

            case "Quản lý tài khoản":
                Intent accountIntent = new Intent(this, AccountActivity.class);
                startActivity(accountIntent);
                break;

            // Chức năng admin
            case "Quản lý vaccine":
                Intent vaccineIntent = new Intent(this, VaccineManagementActivity.class);
                startActivity(vaccineIntent);
                break;

            case "Thống kê tổng quan":
                Intent statisticsIntent = new Intent(this, StatisticsActivity.class);
                startActivity(statisticsIntent);
                break;

            case "Quản lý người dùng":
                Intent userManagementIntent = new Intent(this, UserManagementActivity.class);
                startActivity(userManagementIntent);
                break;

            case "Quét mã QR":
                Intent qrIntent = new Intent(this, QRScannerActivity.class);
                startActivity(qrIntent);
                break;

            case "Cập nhật trạng thái":
                Intent updateIntent = new Intent(this, UpdateStatusActivity.class);
                startActivity(updateIntent);
                break;

            case "Báo cáo tiêm chủng":
                Intent reportIntent = new Intent(this, ReportActivity.class);
                startActivity(reportIntent);
                break;

            case "Cấu hình hệ thống":
                Intent settingsIntent = new Intent(this, SystemSettingsActivity.class);
                startActivity(settingsIntent);
                break;

            case "Backup dữ liệu":
                Intent backupIntent = new Intent(this, BackupActivity.class);
                startActivity(backupIntent);
                break;

            case "Lịch sử hoạt động":
                Intent logIntent = new Intent(this, ActivityLogActivity.class);
                startActivity(logIntent);
                break;

            case "StatisticsActivity":
                Intent analyticsIntent = new Intent(this, StatisticsActivity.class);
                startActivity(analyticsIntent);
                break;

            case "SettingsActivity":
                Intent systemSettingsIntent = new Intent(this, SettingsActivity.class);
                startActivity(systemSettingsIntent);
                break;

            // Chức năng user mới
            case "Tìm kiếm vaccine":
                Intent searchIntent = new Intent(this, VaccineSearchActivity.class);
                startActivity(searchIntent);
                break;

            case "Lịch tiêm chủng":
                Intent vaccinationScheduleIntent = new Intent(this, VaccinationScheduleActivity.class);
                startActivity(vaccinationScheduleIntent);
                break;

            case "Nhắc nhở tiêm":
                Intent reminderIntent = new Intent(this, ReminderActivity.class);
                startActivity(reminderIntent);
                break;

            case "Tư vấn sức khỏe":
                Intent consultationIntent = new Intent(this, ConsultationActivity.class);
                startActivity(consultationIntent);
                break;

            case "Đánh giá dịch vụ":
                Intent ratingIntent = new Intent(this, RatingActivity.class);
                startActivity(ratingIntent);
                break;

            case "Liên hệ hỗ trợ":
                Intent supportIntent = new Intent(this, SupportActivity.class);
                startActivity(supportIntent);
                break;

            // ========== CHỨC NĂNG MỚI ==========
            case "📋 Quản lý chiến dịch":
                Intent campaignIntent = new Intent(this, CampaignManagementActivity.class);
                startActivity(campaignIntent);
                break;

            case "🏥 Quản lý trung tâm":
                Intent centerIntent = new Intent(this, CenterManagementActivity.class);
                startActivity(centerIntent);
                break;

            case "💉 Quản lý lô vaccine":
                Intent batchIntent = new Intent(this, BatchManagementActivity.class);
                startActivity(batchIntent);
                break;

            case "⏳ Danh sách chờ":
                Intent waitingListIntent = new Intent(this, WaitingListManagementActivity.class);
                startActivity(waitingListIntent);
                break;

            case "📊 Analytics nâng cao":
                Intent advancedAnalyticsIntent = new Intent(this, AdvancedAnalyticsActivity.class);
                startActivity(advancedAnalyticsIntent);
                break;

            case "📱 QR Check-in":
                Intent qrCheckInIntent = new Intent(this, QRCheckInActivity.class);
                startActivity(qrCheckInIntent);
                break;

            default:
                showToast("Tính năng: " + featureName + " - Đang phát triển");
                break;
        }
    }

    private void loadStatistics() {
        // Load user statistics
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            // Load appointments count
            List<Appointment> appointments = databaseHelper.getUserAppointments(currentUser.getId());
            tvTotalAppointments.setText(String.valueOf(appointments.size()));

            // Load vaccines count
            try {
                List<Vaccine> vaccines = databaseHelper.getAllVaccines();
                tvTotalVaccines.setText(String.valueOf(vaccines.size()));
            } catch (Exception e) {
                tvTotalVaccines.setText("0");
            }

            // Load unread notifications count
            int unreadCount = databaseHelper.getUnreadNotificationCount(currentUser.getId());
            tvUnreadNotifications.setText(String.valueOf(unreadCount));
        }
    }

    private void startAnimations() {
        // Animation cho welcome text
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        tvWelcome.startAnimation(fadeIn);

        // Animation cho statistics cards
        new Handler().postDelayed(() -> {
            Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
            tvTotalAppointments.startAnimation(slideIn);
            tvTotalVaccines.startAnimation(slideIn);
            tvUnreadNotifications.startAnimation(slideIn);
        }, 200);

        // Animation cho grid view với delay
        new Handler().postDelayed(() -> {
            Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_left);
            gridViewFeatures.startAnimation(slideIn);
        }, 400);

        // Pulse animation cho các feature items
        new Handler().postDelayed(() -> {
            for (int i = 0; i < gridViewFeatures.getChildCount(); i++) {
                View child = gridViewFeatures.getChildAt(i);
                if (child != null) {
                    Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
                    child.startAnimation(pulse);
                }
            }
        }, 1000);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}