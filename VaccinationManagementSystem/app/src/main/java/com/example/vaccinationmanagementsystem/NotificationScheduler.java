package com.example.vaccinationmanagementsystem;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Service to schedule and send automatic notifications
 */
public class NotificationScheduler {
    
    private static final String CHANNEL_ID = "vaccination_reminders";
    private static final String CHANNEL_NAME = "Vaccination Reminders";
    private static final int NOTIFICATION_ID_BASE = 1000;
    
    private Context context;
    private DatabaseHelper databaseHelper;
    private NotificationManager notificationManager;
    
    public NotificationScheduler(Context context) {
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }
    
    /**
     * Create notification channel (required for Android 8.0+)
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Nhắc nhở lịch tiêm chủng");
            channel.enableVibration(true);
            channel.enableLights(true);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    /**
     * Check and send reminders for upcoming appointments (next 24 hours)
     */
    public void checkAndSendAppointmentReminders() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String tomorrow = sdf.format(getTomorrowDate());
        
        // Get all appointments for tomorrow
        List<Appointment> appointments = databaseHelper.getAppointmentsByDate(tomorrow);
        
        for (Appointment appointment : appointments) {
            User user = databaseHelper.getUserById(appointment.getUserId());
            if (user != null) {
                // Send notification
                sendNotification(
                    user.getId(),
                    "Nhắc nhở lịch hẹn tiêm chủng",
                    "Bạn có lịch hẹn tiêm " + appointment.getVaccineType() + 
                    " vào ngày mai lúc " + appointment.getTime() + 
                    " tại " + appointment.getLocation(),
                    "appointment_reminder"
                );
                
                // Save to database
                databaseHelper.addNotification(
                    user.getId(),
                    "Nhắc nhở lịch hẹn",
                    "Lịch hẹn tiêm " + appointment.getVaccineType() + " - " + tomorrow + " " + appointment.getTime(),
                    "reminder"
                );
            }
        }
    }
    
    /**
     * Check and send reminders for next doses
     */
    public void checkAndSendNextDoseReminders() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        String next7Days = sdf.format(getDateAfterDays(7));
        
        // Get vaccination records with upcoming next doses
        List<VaccinationRecord> records = databaseHelper.getRecordsWithUpcomingDoses(today, next7Days);
        
        for (VaccinationRecord record : records) {
            User user = databaseHelper.getUserById(record.getUserId());
            if (user != null) {
                int currentDose = record.getDoseNumber();
                int totalDoses = record.getTotalDoses();
                
                if (currentDose < totalDoses) {
                    sendNotification(
                        user.getId(),
                        "Nhắc nhở tiêm mũi tiếp theo",
                        "Đã đến lúc tiêm mũi " + (currentDose + 1) + "/" + totalDoses + 
                        " vaccine " + record.getVaccineName() + 
                        ". Ngày dự kiến: " + record.getNextDoseDate(),
                        "next_dose_reminder"
                    );
                    
                    databaseHelper.addNotification(
                        user.getId(),
                        "Nhắc nhở mũi tiếp theo",
                        "Tiêm mũi " + (currentDose + 1) + " - " + record.getVaccineName(),
                        "reminder"
                    );
                }
            }
        }
    }
    
    /**
     * Send post-vaccination survey reminders (3 days after vaccination)
     */
    public void checkAndSendSurveyReminders() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String threeDaysAgo = sdf.format(getDateAfterDays(-3));
        
        // Get recent vaccination records
        List<VaccinationRecord> recentRecords = databaseHelper.getVaccinationRecordsByDate(threeDaysAgo);
        
        for (VaccinationRecord record : recentRecords) {
            User user = databaseHelper.getUserById(record.getUserId());
            if (user != null) {
                // Check if survey already completed
                // boolean surveyCompleted = databaseHelper.isSurveyCompleted(record.getId());
                boolean surveyCompleted = false; // Mock
                
                if (!surveyCompleted) {
                    sendNotification(
                        user.getId(),
                        "Khảo sát sau tiêm chủng",
                        "Vui lòng hoàn thành khảo sát về tác dụng phụ sau khi tiêm " + 
                        record.getVaccineName() + " vào ngày " + record.getVaccinationDate(),
                        "survey_reminder"
                    );
                    
                    databaseHelper.addNotification(
                        user.getId(),
                        "Khảo sát sau tiêm",
                        "Vui lòng hoàn thành khảo sát - " + record.getVaccineName(),
                        "survey"
                    );
                }
            }
        }
    }
    
    /**
     * Send notification about available slots from waiting list
     */
    public void notifyWaitingListSlotAvailable(int userId, String vaccineName, String centerName, String date, String time) {
        sendNotification(
            userId,
            "Có slot trống!",
            "Đã có slot tiêm " + vaccineName + " tại " + centerName + 
            " vào " + date + " lúc " + time + ". Vui lòng đặt lịch sớm!",
            "slot_available"
        );
        
        databaseHelper.addNotification(
            userId,
            "Có slot trống",
            vaccineName + " - " + centerName + " - " + date + " " + time,
            "waiting_list"
        );
    }
    
    /**
     * Send notification about campaign
     */
    public void notifyCampaign(int userId, Campaign campaign) {
        sendNotification(
            userId,
            "Chiến dịch tiêm chủng mới",
            campaign.getName() + ": " + campaign.getDescription() + 
            ". Thời gian: " + campaign.getStartDate() + " đến " + campaign.getEndDate(),
            "campaign"
        );
        
        databaseHelper.addNotification(
            userId,
            "Chiến dịch mới: " + campaign.getName(),
            campaign.getDescription(),
            "campaign"
        );
    }
    
    /**
     * Send system notification
     */
    private void sendNotification(int userId, String title, String message, String type) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("notification_type", type);
        intent.putExtra("user_id", userId);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            NOTIFICATION_ID_BASE + userId, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Would use custom icon
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(new long[]{0, 500, 200, 500});
        
        notificationManager.notify(NOTIFICATION_ID_BASE + userId, builder.build());
    }
    
    /**
     * Schedule daily check (would use WorkManager in real implementation)
     */
    public void scheduleDailyCheck() {
        // In real implementation, would use WorkManager to schedule periodic tasks
        // Example:
        // PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
        //     NotificationWorker.class, 24, TimeUnit.HOURS)
        //     .build();
        // WorkManager.getInstance(context).enqueue(workRequest);
        
        // For now, just run checks immediately
        checkAndSendAppointmentReminders();
        checkAndSendNextDoseReminders();
        checkAndSendSurveyReminders();
    }
    
    // Helper methods
    private Date getTomorrowDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        return calendar.getTime();
    }
    
    private Date getDateAfterDays(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTime();
    }
}




