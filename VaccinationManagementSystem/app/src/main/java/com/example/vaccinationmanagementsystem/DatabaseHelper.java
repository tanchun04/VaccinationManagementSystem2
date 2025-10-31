package com.example.vaccinationmanagementsystem;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "VaccinationDB";
    private static final int DATABASE_VERSION = 6; // Added clinic and citizen users

    // Bảng Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_PHONE = "phone_number";
    private static final String COLUMN_DATE_OF_BIRTH = "date_of_birth";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_ROLE = "role";
    private static final String COLUMN_CREATED_AT = "created_at";

    // Bảng Password Reset Tokens
    private static final String TABLE_PASSWORD_RESET = "password_reset";
    private static final String COLUMN_TOKEN_ID = "id";
    private static final String COLUMN_USER_ID_FK = "user_id";
    private static final String COLUMN_TOKEN = "token";
    private static final String COLUMN_EXPIRES_AT = "expires_at";
    private static final String COLUMN_USED = "used";

    // Bảng Appointments (Lịch hẹn cá nhân)
    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String COLUMN_APPOINTMENT_ID = "id";
    private static final String COLUMN_APPOINTMENT_USER_ID = "user_id";
    private static final String COLUMN_APPOINTMENT_DATE = "appointment_date";
    private static final String COLUMN_APPOINTMENT_TIME = "appointment_time";
    private static final String COLUMN_VACCINE_TYPE = "vaccine_type";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_APPOINTMENT_STATUS = "status";
    private static final String COLUMN_NOTES = "notes";
    private static final String COLUMN_CREATED_AT_APPOINTMENT = "created_at";

    // Bảng Vaccination Records (Hồ sơ tiêm chủng cá nhân)
    private static final String TABLE_VACCINATION_RECORDS = "vaccination_records";
    private static final String COLUMN_RECORD_ID = "id";
    private static final String COLUMN_RECORD_USER_ID = "user_id";
    private static final String COLUMN_VACCINE_NAME = "vaccine_name";
    private static final String COLUMN_VACCINATION_DATE = "vaccination_date";
    private static final String COLUMN_RECORD_BATCH_NUMBER = "batch_number";
    private static final String COLUMN_DOSE_NUMBER = "dose_number";
    private static final String COLUMN_TOTAL_DOSES = "total_doses";
    private static final String COLUMN_NEXT_DOSE_DATE = "next_dose_date";
    private static final String COLUMN_DOCTOR_NAME = "doctor_name";
    private static final String COLUMN_SIDE_EFFECTS = "side_effects";
    private static final String COLUMN_CREATED_AT_RECORD = "created_at";

    // Bảng Certificates (Chứng chỉ tiêm chủng cá nhân)
    private static final String TABLE_CERTIFICATES = "certificates";
    private static final String COLUMN_CERTIFICATE_ID = "id";
    private static final String COLUMN_CERTIFICATE_USER_ID = "user_id";
    private static final String COLUMN_CERTIFICATE_NUMBER = "certificate_number";
    private static final String COLUMN_ISSUE_DATE = "issue_date";
    private static final String COLUMN_EXPIRY_DATE = "expiry_date";
    private static final String COLUMN_ISSUING_AUTHORITY = "issuing_authority";
    private static final String COLUMN_QR_CODE = "qr_code";
    private static final String COLUMN_CREATED_AT_CERTIFICATE = "created_at";

    // Bảng Notifications (Thông báo cá nhân)
    private static final String TABLE_NOTIFICATIONS = "notifications";
    private static final String COLUMN_NOTIFICATION_ID = "id";
    private static final String COLUMN_NOTIFICATION_USER_ID = "user_id";
    private static final String COLUMN_NOTIFICATION_TITLE = "title";
    private static final String COLUMN_NOTIFICATION_MESSAGE = "message";
    private static final String COLUMN_NOTIFICATION_TYPE = "type";
    private static final String COLUMN_NOTIFICATION_READ = "is_read";
    private static final String COLUMN_CREATED_AT_NOTIFICATION = "created_at";

    // Bảng Vaccines (Quản lý vaccine)
    private static final String TABLE_VACCINES = "vaccines";
    private static final String COLUMN_VACCINE_ID = "id";
    private static final String COLUMN_VACCINE_DESCRIPTION = "description";
    private static final String COLUMN_VACCINE_MANUFACTURER = "manufacturer";
    private static final String COLUMN_VACCINE_STOCK = "stock_quantity";
    private static final String COLUMN_VACCINE_PRICE = "price";
    private static final String COLUMN_CREATED_AT_VACCINE = "created_at";

    // Bảng Vaccination Centers (Trung tâm tiêm chủng)
    private static final String TABLE_CENTERS = "vaccination_centers";
    private static final String COLUMN_CENTER_ID = "id";
    private static final String COLUMN_CENTER_NAME = "name";
    private static final String COLUMN_CENTER_ADDRESS = "address";
    private static final String COLUMN_CENTER_DISTRICT = "district";
    private static final String COLUMN_CENTER_PHONE = "phone";
    private static final String COLUMN_CENTER_HOURS = "operating_hours";
    private static final String COLUMN_CENTER_CAPACITY = "daily_capacity";
    private static final String COLUMN_CENTER_ACTIVE = "is_active";
    private static final String COLUMN_CENTER_LAT = "latitude";
    private static final String COLUMN_CENTER_LNG = "longitude";
    private static final String COLUMN_CREATED_AT_CENTER = "created_at";

    // Bảng Time Slots (Khung giờ)
    private static final String TABLE_TIME_SLOTS = "time_slots";
    private static final String COLUMN_SLOT_ID = "id";
    private static final String COLUMN_SLOT_CENTER_ID = "center_id";
    private static final String COLUMN_SLOT_DATE = "date";
    private static final String COLUMN_SLOT_TIME = "time_slot";
    private static final String COLUMN_SLOT_MAX = "max_capacity";
    private static final String COLUMN_SLOT_CURRENT = "current_bookings";
    private static final String COLUMN_SLOT_ACTIVE = "is_active";
    // Aliases for compatibility
    private static final String COLUMN_SLOT_CAPACITY = COLUMN_SLOT_MAX;
    private static final String COLUMN_SLOT_BOOKED = COLUMN_SLOT_CURRENT;

    // Bảng Campaigns (Chiến dịch tiêm chủng)
    private static final String TABLE_CAMPAIGNS = "campaigns";
    private static final String COLUMN_CAMPAIGN_ID = "id";
    private static final String COLUMN_CAMPAIGN_NAME = "name";
    private static final String COLUMN_CAMPAIGN_DESC = "description";
    private static final String COLUMN_CAMPAIGN_VACCINE = "vaccine_type";
    private static final String COLUMN_CAMPAIGN_START = "start_date";
    private static final String COLUMN_CAMPAIGN_END = "end_date";
    private static final String COLUMN_CAMPAIGN_AGE_GROUP = "target_age_group";
    private static final String COLUMN_CAMPAIGN_HIGH_RISK = "target_high_risk";
    private static final String COLUMN_CAMPAIGN_TARGET = "target_group";
    private static final String COLUMN_CAMPAIGN_GOAL = "target_goal";
    private static final String COLUMN_CAMPAIGN_CURRENT = "current_count";
    private static final String COLUMN_CAMPAIGN_STATUS = "status";
    private static final String COLUMN_CAMPAIGN_CREATED_BY = "created_by";
    private static final String COLUMN_CREATED_AT_CAMPAIGN = "created_at";

    // Bảng Vaccine Batches (Lô vaccine)
    private static final String TABLE_BATCHES = "vaccine_batches";
    private static final String COLUMN_BATCH_ID = "id";
    private static final String COLUMN_BATCH_VACCINE_ID = "vaccine_id";
    private static final String COLUMN_BATCH_NUMBER = "batch_number";
    private static final String COLUMN_BATCH_QUANTITY = "quantity";
    private static final String COLUMN_BATCH_RECEIVED = "received_date";
    private static final String COLUMN_BATCH_EXPIRY = "expiry_date";
    private static final String COLUMN_BATCH_CENTER_ID = "center_id";
    private static final String COLUMN_BATCH_USED = "used_quantity";
    private static final String COLUMN_BATCH_WASTED = "wasted_quantity";
    private static final String COLUMN_BATCH_WASTE_REASON = "wastage_reason";
    private static final String COLUMN_BATCH_STATUS = "status";
    private static final String COLUMN_CREATED_AT_BATCH = "created_at";

    // Bảng Waiting List (Danh sách chờ)
    private static final String TABLE_WAITING_LIST = "waiting_list";
    private static final String COLUMN_WAIT_ID = "id";
    private static final String COLUMN_WAIT_USER_ID = "user_id";
    private static final String COLUMN_WAIT_VACCINE = "vaccine_type";
    private static final String COLUMN_WAIT_CENTER_ID = "preferred_center_id";
    private static final String COLUMN_WAIT_DATE = "preferred_date";
    private static final String COLUMN_WAIT_PREFERRED_DATE = COLUMN_WAIT_DATE; // Alias
    private static final String COLUMN_WAIT_PRIORITY = "priority_score";
    private static final String COLUMN_WAIT_ADDED_AT = "added_at";
    private static final String COLUMN_CREATED_AT_WAITING = COLUMN_WAIT_ADDED_AT; // Alias
    private static final String COLUMN_WAIT_STATUS = "status";
    private static final String COLUMN_WAIT_NOTIFIED_AT = "notified_at";
    // Aliases for onUpgrade compatibility
    private static final String COLUMN_WAITING_ID = COLUMN_WAIT_ID;
    private static final String COLUMN_WAITING_USER_ID = COLUMN_WAIT_USER_ID;
    private static final String COLUMN_WAITING_VACCINE_TYPE = COLUMN_WAIT_VACCINE;
    private static final String COLUMN_WAITING_CENTER_ID = COLUMN_WAIT_CENTER_ID;
    private static final String COLUMN_WAITING_PRIORITY = COLUMN_WAIT_PRIORITY;
    private static final String COLUMN_WAITING_STATUS = COLUMN_WAIT_STATUS;
    private static final String COLUMN_WAITING_DATE = COLUMN_WAIT_DATE;

    // Bảng No-Show History (Lịch sử không đến)
    private static final String TABLE_NO_SHOW = "no_show_history";
    private static final String COLUMN_NO_SHOW_ID = "id";
    private static final String COLUMN_NO_SHOW_USER_ID = "user_id";
    private static final String COLUMN_NO_SHOW_APPOINTMENT_ID = "appointment_id";
    private static final String COLUMN_NO_SHOW_DATE = "scheduled_date";
    private static final String COLUMN_NO_SHOW_REASON = "reason";
    private static final String COLUMN_CREATED_AT_NO_SHOW = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng Users
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COLUMN_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COLUMN_PASSWORD + " TEXT NOT NULL, " +
                COLUMN_FULL_NAME + " TEXT NOT NULL, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_DATE_OF_BIRTH + " TEXT, " +
                COLUMN_ADDRESS + " TEXT, " +
                COLUMN_ROLE + " TEXT DEFAULT 'user', " +
                COLUMN_CREATED_AT + " TEXT NOT NULL" +
                ")";

        // Tạo bảng Password Reset
        String createPasswordResetTable = "CREATE TABLE " + TABLE_PASSWORD_RESET + " (" +
                COLUMN_TOKEN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_ID_FK + " INTEGER NOT NULL, " +
                COLUMN_TOKEN + " TEXT UNIQUE NOT NULL, " +
                COLUMN_EXPIRES_AT + " TEXT NOT NULL, " +
                COLUMN_USED + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY (" + COLUMN_USER_ID_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Appointments
        String createAppointmentsTable = "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                COLUMN_APPOINTMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_APPOINTMENT_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_APPOINTMENT_DATE + " TEXT NOT NULL, " +
                COLUMN_APPOINTMENT_TIME + " TEXT NOT NULL, " +
                COLUMN_VACCINE_TYPE + " TEXT NOT NULL, " +
                COLUMN_LOCATION + " TEXT NOT NULL, " +
                COLUMN_STATUS + " TEXT DEFAULT 'pending', " +
                COLUMN_NOTES + " TEXT, " +
                COLUMN_CREATED_AT_APPOINTMENT + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_APPOINTMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Vaccination Records
        String createVaccinationRecordsTable = "CREATE TABLE " + TABLE_VACCINATION_RECORDS + " (" +
                COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RECORD_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_VACCINE_NAME + " TEXT NOT NULL, " +
                COLUMN_VACCINATION_DATE + " TEXT NOT NULL, " +
                COLUMN_RECORD_BATCH_NUMBER + " TEXT, " +
                COLUMN_DOSE_NUMBER + " INTEGER NOT NULL, " +
                COLUMN_TOTAL_DOSES + " INTEGER NOT NULL, " +
                COLUMN_NEXT_DOSE_DATE + " TEXT, " +
                COLUMN_DOCTOR_NAME + " TEXT, " +
                COLUMN_SIDE_EFFECTS + " TEXT, " +
                COLUMN_CREATED_AT_RECORD + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_RECORD_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Certificates
        String createCertificatesTable = "CREATE TABLE " + TABLE_CERTIFICATES + " (" +
                COLUMN_CERTIFICATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CERTIFICATE_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_CERTIFICATE_NUMBER + " TEXT UNIQUE NOT NULL, " +
                COLUMN_ISSUE_DATE + " TEXT NOT NULL, " +
                COLUMN_EXPIRY_DATE + " TEXT NOT NULL, " +
                COLUMN_ISSUING_AUTHORITY + " TEXT NOT NULL, " +
                COLUMN_QR_CODE + " TEXT, " +
                COLUMN_CREATED_AT_CERTIFICATE + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_CERTIFICATE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Notifications
        String createNotificationsTable = "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                COLUMN_NOTIFICATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOTIFICATION_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_NOTIFICATION_TITLE + " TEXT NOT NULL, " +
                COLUMN_NOTIFICATION_MESSAGE + " TEXT NOT NULL, " +
                COLUMN_NOTIFICATION_TYPE + " TEXT NOT NULL, " +
                COLUMN_NOTIFICATION_READ + " INTEGER DEFAULT 0, " +
                COLUMN_CREATED_AT_NOTIFICATION + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_NOTIFICATION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Vaccination Centers
        String createCentersTable = "CREATE TABLE " + TABLE_CENTERS + " (" +
                COLUMN_CENTER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CENTER_NAME + " TEXT NOT NULL, " +
                COLUMN_CENTER_ADDRESS + " TEXT NOT NULL, " +
                COLUMN_CENTER_DISTRICT + " TEXT, " +
                COLUMN_CENTER_PHONE + " TEXT, " +
                COLUMN_CENTER_HOURS + " TEXT, " +
                COLUMN_CENTER_CAPACITY + " INTEGER DEFAULT 100, " +
                COLUMN_CENTER_ACTIVE + " INTEGER DEFAULT 1, " +
                COLUMN_CENTER_LAT + " REAL DEFAULT 0, " +
                COLUMN_CENTER_LNG + " REAL DEFAULT 0, " +
                COLUMN_CREATED_AT_CENTER + " TEXT NOT NULL" +
                ")";

        // Tạo bảng Time Slots
        String createTimeSlotsTable = "CREATE TABLE " + TABLE_TIME_SLOTS + " (" +
                COLUMN_SLOT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SLOT_CENTER_ID + " INTEGER NOT NULL, " +
                COLUMN_SLOT_DATE + " TEXT NOT NULL, " +
                COLUMN_SLOT_TIME + " TEXT NOT NULL, " +
                COLUMN_SLOT_MAX + " INTEGER DEFAULT 20, " +
                COLUMN_SLOT_CURRENT + " INTEGER DEFAULT 0, " +
                COLUMN_SLOT_ACTIVE + " INTEGER DEFAULT 1, " +
                "FOREIGN KEY (" + COLUMN_SLOT_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                ")";

        // Tạo bảng Campaigns
        String createCampaignsTable = "CREATE TABLE " + TABLE_CAMPAIGNS + " (" +
                COLUMN_CAMPAIGN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CAMPAIGN_NAME + " TEXT NOT NULL, " +
                COLUMN_CAMPAIGN_DESC + " TEXT, " +
                COLUMN_CAMPAIGN_VACCINE + " TEXT, " +
                COLUMN_CAMPAIGN_START + " TEXT NOT NULL, " +
                COLUMN_CAMPAIGN_END + " TEXT NOT NULL, " +
                COLUMN_CAMPAIGN_AGE_GROUP + " TEXT, " +
                COLUMN_CAMPAIGN_HIGH_RISK + " INTEGER DEFAULT 0, " +
                COLUMN_CAMPAIGN_TARGET + " TEXT, " +
                COLUMN_CAMPAIGN_GOAL + " INTEGER DEFAULT 0, " +
                COLUMN_CAMPAIGN_CURRENT + " INTEGER DEFAULT 0, " +
                COLUMN_CAMPAIGN_STATUS + " TEXT DEFAULT 'active', " +
                COLUMN_CAMPAIGN_CREATED_BY + " INTEGER, " +
                COLUMN_CREATED_AT_CAMPAIGN + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_CAMPAIGN_CREATED_BY + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";

        // Tạo bảng Vaccine Batches
        String createBatchesTable = "CREATE TABLE " + TABLE_BATCHES + " (" +
                COLUMN_BATCH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BATCH_VACCINE_ID + " INTEGER NOT NULL, " +
                COLUMN_BATCH_NUMBER + " TEXT UNIQUE NOT NULL, " +
                COLUMN_BATCH_QUANTITY + " INTEGER NOT NULL, " +
                COLUMN_BATCH_RECEIVED + " TEXT NOT NULL, " +
                COLUMN_BATCH_EXPIRY + " TEXT NOT NULL, " +
                COLUMN_BATCH_CENTER_ID + " INTEGER NOT NULL, " +
                COLUMN_BATCH_USED + " INTEGER DEFAULT 0, " +
                COLUMN_BATCH_WASTED + " INTEGER DEFAULT 0, " +
                COLUMN_BATCH_WASTE_REASON + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_BATCH_VACCINE_ID + ") REFERENCES " + TABLE_VACCINES + "(" + COLUMN_VACCINE_ID + "), " +
                "FOREIGN KEY (" + COLUMN_BATCH_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                ")";

        // Tạo bảng Waiting List
        String createWaitingListTable = "CREATE TABLE " + TABLE_WAITING_LIST + " (" +
                COLUMN_WAIT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_WAIT_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_WAIT_VACCINE + " TEXT NOT NULL, " +
                COLUMN_WAIT_CENTER_ID + " INTEGER, " +
                COLUMN_WAIT_DATE + " TEXT, " +
                COLUMN_WAIT_PRIORITY + " INTEGER DEFAULT 0, " +
                COLUMN_WAIT_ADDED_AT + " TEXT NOT NULL, " +
                COLUMN_WAIT_STATUS + " TEXT DEFAULT 'waiting', " +
                COLUMN_WAIT_NOTIFIED_AT + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_WAIT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY (" + COLUMN_WAIT_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                ")";

        // Tạo bảng No-Show History
        String createNoShowTable = "CREATE TABLE " + TABLE_NO_SHOW + " (" +
                COLUMN_NO_SHOW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NO_SHOW_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_NO_SHOW_APPOINTMENT_ID + " INTEGER NOT NULL, " +
                COLUMN_NO_SHOW_DATE + " TEXT NOT NULL, " +
                COLUMN_CREATED_AT_NO_SHOW + " TEXT NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_NO_SHOW_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY (" + COLUMN_NO_SHOW_APPOINTMENT_ID + ") REFERENCES " + TABLE_APPOINTMENTS + "(" + COLUMN_APPOINTMENT_ID + ")" +
                ")";

        // Thực thi tạo bảng
        db.execSQL(createUsersTable);
        db.execSQL(createPasswordResetTable);
        db.execSQL(createAppointmentsTable);
        db.execSQL(createVaccinationRecordsTable);
        db.execSQL(createCertificatesTable);
        db.execSQL(createNotificationsTable);
        db.execSQL(createCentersTable);
        db.execSQL(createTimeSlotsTable);
        db.execSQL(createCampaignsTable);
        db.execSQL(createBatchesTable);
        db.execSQL(createWaitingListTable);
        db.execSQL(createNoShowTable);

        // Thêm admin mặc định
        insertDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Tạo các bảng mới cho version 2
            String createAppointmentsTable = "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                    COLUMN_APPOINTMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_APPOINTMENT_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_APPOINTMENT_DATE + " TEXT NOT NULL, " +
                    COLUMN_APPOINTMENT_TIME + " TEXT NOT NULL, " +
                    COLUMN_VACCINE_TYPE + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_STATUS + " TEXT DEFAULT 'pending', " +
                    COLUMN_NOTES + " TEXT, " +
                    COLUMN_CREATED_AT_APPOINTMENT + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_APPOINTMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

            String createVaccinationRecordsTable = "CREATE TABLE " + TABLE_VACCINATION_RECORDS + " (" +
                    COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_RECORD_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_VACCINE_NAME + " TEXT NOT NULL, " +
                    COLUMN_VACCINATION_DATE + " TEXT NOT NULL, " +
                    COLUMN_RECORD_BATCH_NUMBER + " TEXT, " +
                    COLUMN_DOSE_NUMBER + " INTEGER NOT NULL, " +
                    COLUMN_TOTAL_DOSES + " INTEGER NOT NULL, " +
                    COLUMN_NEXT_DOSE_DATE + " TEXT, " +
                    COLUMN_DOCTOR_NAME + " TEXT, " +
                    COLUMN_SIDE_EFFECTS + " TEXT, " +
                    COLUMN_CREATED_AT_RECORD + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_RECORD_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

            String createCertificatesTable = "CREATE TABLE " + TABLE_CERTIFICATES + " (" +
                    COLUMN_CERTIFICATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CERTIFICATE_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_CERTIFICATE_NUMBER + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_ISSUE_DATE + " TEXT NOT NULL, " +
                    COLUMN_EXPIRY_DATE + " TEXT NOT NULL, " +
                    COLUMN_ISSUING_AUTHORITY + " TEXT NOT NULL, " +
                    COLUMN_QR_CODE + " TEXT, " +
                    COLUMN_CREATED_AT_CERTIFICATE + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_CERTIFICATE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

            String createNotificationsTable = "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                    COLUMN_NOTIFICATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOTIFICATION_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_NOTIFICATION_TITLE + " TEXT NOT NULL, " +
                    COLUMN_NOTIFICATION_MESSAGE + " TEXT NOT NULL, " +
                    COLUMN_NOTIFICATION_TYPE + " TEXT NOT NULL, " +
                    COLUMN_NOTIFICATION_READ + " INTEGER DEFAULT 0, " +
                    COLUMN_CREATED_AT_NOTIFICATION + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_NOTIFICATION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

            String createVaccinesTable = "CREATE TABLE " + TABLE_VACCINES + " (" +
                    COLUMN_VACCINE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_VACCINE_NAME + " TEXT NOT NULL, " +
                    COLUMN_VACCINE_DESCRIPTION + " TEXT, " +
                    COLUMN_VACCINE_MANUFACTURER + " TEXT, " +
                    COLUMN_VACCINE_STOCK + " INTEGER DEFAULT 0, " +
                    COLUMN_VACCINE_PRICE + " REAL DEFAULT 0.0, " +
                    COLUMN_CREATED_AT_VACCINE + " TEXT NOT NULL" +
                    ")";

            db.execSQL(createAppointmentsTable);
            db.execSQL(createVaccinationRecordsTable);
            db.execSQL(createCertificatesTable);
            db.execSQL(createNotificationsTable);
            db.execSQL(createVaccinesTable);
        }
        
        if (oldVersion < 4) {
            // Tạo các bảng mới cho version 4
            
            // Vaccination Centers table
            String createCentersTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CENTERS + " (" +
                    COLUMN_CENTER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CENTER_NAME + " TEXT NOT NULL, " +
                    COLUMN_CENTER_ADDRESS + " TEXT NOT NULL, " +
                    COLUMN_CENTER_DISTRICT + " TEXT, " +
                    COLUMN_CENTER_PHONE + " TEXT, " +
                    COLUMN_CENTER_HOURS + " TEXT, " +
                    COLUMN_CENTER_CAPACITY + " INTEGER DEFAULT 100, " +
                    COLUMN_CENTER_ACTIVE + " INTEGER DEFAULT 1, " +
                    COLUMN_CENTER_LAT + " REAL, " +
                    COLUMN_CENTER_LNG + " REAL, " +
                    COLUMN_CREATED_AT_CENTER + " TEXT NOT NULL" +
                    ")";
            
            // Time Slots table
            String createTimeSlotsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_TIME_SLOTS + " (" +
                    COLUMN_SLOT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_SLOT_CENTER_ID + " INTEGER NOT NULL, " +
                    COLUMN_SLOT_DATE + " TEXT NOT NULL, " +
                    COLUMN_SLOT_TIME + " TEXT NOT NULL, " +
                    COLUMN_SLOT_MAX + " INTEGER DEFAULT 20, " +
                    COLUMN_SLOT_CURRENT + " INTEGER DEFAULT 0, " +
                    COLUMN_SLOT_ACTIVE + " INTEGER DEFAULT 1, " +
                    "FOREIGN KEY (" + COLUMN_SLOT_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                    ")";
            
            // Campaigns table
            String createCampaignsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CAMPAIGNS + " (" +
                    COLUMN_CAMPAIGN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CAMPAIGN_NAME + " TEXT NOT NULL, " +
                    COLUMN_CAMPAIGN_DESC + " TEXT, " +
                    COLUMN_CAMPAIGN_VACCINE + " TEXT, " +
                    COLUMN_CAMPAIGN_START + " TEXT NOT NULL, " +
                    COLUMN_CAMPAIGN_END + " TEXT NOT NULL, " +
                    COLUMN_CAMPAIGN_AGE_GROUP + " TEXT, " +
                    COLUMN_CAMPAIGN_HIGH_RISK + " INTEGER DEFAULT 0, " +
                    COLUMN_CAMPAIGN_TARGET + " TEXT, " +
                    COLUMN_CAMPAIGN_GOAL + " INTEGER DEFAULT 0, " +
                    COLUMN_CAMPAIGN_CURRENT + " INTEGER DEFAULT 0, " +
                    COLUMN_CAMPAIGN_STATUS + " TEXT DEFAULT 'active', " +
                    COLUMN_CAMPAIGN_CREATED_BY + " INTEGER, " +
                    COLUMN_CREATED_AT_CAMPAIGN + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_CAMPAIGN_CREATED_BY + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";
            
            // Vaccine Batches table
            String createBatchesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_BATCHES + " (" +
                    COLUMN_BATCH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_BATCH_VACCINE_ID + " INTEGER NOT NULL, " +
                    COLUMN_BATCH_NUMBER + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_BATCH_QUANTITY + " INTEGER NOT NULL, " +
                    COLUMN_BATCH_RECEIVED + " TEXT NOT NULL, " +
                    COLUMN_BATCH_EXPIRY + " TEXT NOT NULL, " +
                    COLUMN_BATCH_CENTER_ID + " INTEGER NOT NULL, " +
                    COLUMN_BATCH_USED + " INTEGER DEFAULT 0, " +
                    COLUMN_BATCH_WASTED + " INTEGER DEFAULT 0, " +
                    COLUMN_BATCH_STATUS + " TEXT DEFAULT 'available', " +
                    COLUMN_CREATED_AT_BATCH + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_BATCH_VACCINE_ID + ") REFERENCES " + TABLE_VACCINES + "(" + COLUMN_VACCINE_ID + "), " +
                    "FOREIGN KEY (" + COLUMN_BATCH_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                    ")";
            
            // Waiting List table
            String createWaitingListTable = "CREATE TABLE IF NOT EXISTS " + TABLE_WAITING_LIST + " (" +
                    COLUMN_WAITING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_WAITING_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_WAITING_VACCINE_TYPE + " TEXT NOT NULL, " +
                    COLUMN_WAITING_CENTER_ID + " INTEGER NOT NULL, " +
                    COLUMN_WAITING_PRIORITY + " INTEGER DEFAULT 0, " +
                    COLUMN_WAITING_STATUS + " TEXT DEFAULT 'waiting', " +
                    COLUMN_WAITING_DATE + " TEXT NOT NULL, " +
                    COLUMN_CREATED_AT_WAITING + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_WAITING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                    "FOREIGN KEY (" + COLUMN_WAITING_CENTER_ID + ") REFERENCES " + TABLE_CENTERS + "(" + COLUMN_CENTER_ID + ")" +
                    ")";
            
            // No Show History table
            String createNoShowTable = "CREATE TABLE IF NOT EXISTS " + TABLE_NO_SHOW + " (" +
                    COLUMN_NO_SHOW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NO_SHOW_USER_ID + " INTEGER NOT NULL, " +
                    COLUMN_NO_SHOW_APPOINTMENT_ID + " INTEGER NOT NULL, " +
                    COLUMN_NO_SHOW_DATE + " TEXT NOT NULL, " +
                    COLUMN_NO_SHOW_REASON + " TEXT, " +
                    COLUMN_CREATED_AT_NO_SHOW + " TEXT NOT NULL, " +
                    "FOREIGN KEY (" + COLUMN_NO_SHOW_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                    "FOREIGN KEY (" + COLUMN_NO_SHOW_APPOINTMENT_ID + ") REFERENCES " + TABLE_APPOINTMENTS + "(" + COLUMN_APPOINTMENT_ID + ")" +
                    ")";
            
            db.execSQL(createCentersTable);
            db.execSQL(createTimeSlotsTable);
            db.execSQL(createCampaignsTable);
            db.execSQL(createBatchesTable);
            db.execSQL(createWaitingListTable);
            db.execSQL(createNoShowTable);
            
            Log.d("DatabaseHelper", "Successfully created new tables for version 4");
        }
        
        if (oldVersion < 5) {
            // Fix campaigns table - add missing columns if they don't exist
            try {
                db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN " + COLUMN_CAMPAIGN_VACCINE + " TEXT");
            } catch (Exception e) {
                Log.d("DatabaseHelper", "Column " + COLUMN_CAMPAIGN_VACCINE + " already exists");
            }
            
            try {
                db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN " + COLUMN_CAMPAIGN_TARGET + " TEXT");
            } catch (Exception e) {
                Log.d("DatabaseHelper", "Column " + COLUMN_CAMPAIGN_TARGET + " already exists");
            }
            
            try {
                db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN " + COLUMN_CAMPAIGN_GOAL + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.d("DatabaseHelper", "Column " + COLUMN_CAMPAIGN_GOAL + " already exists");
            }
            
            try {
                db.execSQL("ALTER TABLE " + TABLE_CAMPAIGNS + " ADD COLUMN " + COLUMN_CAMPAIGN_CURRENT + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.d("DatabaseHelper", "Column " + COLUMN_CAMPAIGN_CURRENT + " already exists");
            }
            
            Log.d("DatabaseHelper", "Successfully upgraded campaigns table to version 5");
        }
        
        if (oldVersion < 6) {
            // Insert clinic and citizen users if not exists
            insertClinicAndCitizenUsers(db);
            Log.d("DatabaseHelper", "Successfully added clinic and citizen users in version 6");
        }
    }
    
    private void insertClinicAndCitizenUsers(SQLiteDatabase db) {
        // Check if clinic user exists
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, 
                                 COLUMN_USERNAME + "=?", new String[]{"clinic"}, 
                                 null, null, null);
        
        if (cursor.getCount() == 0) {
            // Clinic account doesn't exist, create it
            ContentValues clinicValues = new ContentValues();
            clinicValues.put(COLUMN_USERNAME, "clinic");
            clinicValues.put(COLUMN_EMAIL, "clinic@vaccination.com");
            clinicValues.put(COLUMN_PASSWORD, "clinic123");
            clinicValues.put(COLUMN_FULL_NAME, "Phòng Khám Đa Khoa ABC");
            clinicValues.put(COLUMN_PHONE, "0287654321");
            clinicValues.put(COLUMN_DATE_OF_BIRTH, "2015-01-01");
            clinicValues.put(COLUMN_ADDRESS, "456 Lê Lợi, Quận 1, TP.HCM");
            clinicValues.put(COLUMN_ROLE, "clinic");
            clinicValues.put(COLUMN_CREATED_AT, getCurrentDateTime());
            db.insert(TABLE_USERS, null, clinicValues);
            Log.d("DatabaseHelper", "Created clinic user");
        }
        cursor.close();
        
        // Check if citizen user exists
        cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, 
                         COLUMN_USERNAME + "=?", new String[]{"citizen"}, 
                         null, null, null);
        
        if (cursor.getCount() == 0) {
            // Citizen account doesn't exist, create it
            ContentValues citizenValues = new ContentValues();
            citizenValues.put(COLUMN_USERNAME, "citizen");
            citizenValues.put(COLUMN_EMAIL, "citizen@gmail.com");
            citizenValues.put(COLUMN_PASSWORD, "citizen123");
            citizenValues.put(COLUMN_FULL_NAME, "Nguyễn Văn A");
            citizenValues.put(COLUMN_PHONE, "0909999999");
            citizenValues.put(COLUMN_DATE_OF_BIRTH, "1995-05-15");
            citizenValues.put(COLUMN_ADDRESS, "789 Trần Hưng Đạo, Quận 5, TP.HCM");
            citizenValues.put(COLUMN_ROLE, "citizen");
            citizenValues.put(COLUMN_CREATED_AT, getCurrentDateTime());
            db.insert(TABLE_USERS, null, citizenValues);
            Log.d("DatabaseHelper", "Created citizen user");
        }
        cursor.close();
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        // Admin account
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USERNAME, "admin");
        adminValues.put(COLUMN_EMAIL, "admin@vaccination.com");
        adminValues.put(COLUMN_PASSWORD, "admin123"); // Trong thực tế nên hash password
        adminValues.put(COLUMN_FULL_NAME, "Quản Trị Viên Hệ Thống");
        adminValues.put(COLUMN_PHONE, "0901234567");
        adminValues.put(COLUMN_DATE_OF_BIRTH, "1990-01-01");
        adminValues.put(COLUMN_ADDRESS, "123 Nguyễn Huệ, Quận 1, TP.HCM");
        adminValues.put(COLUMN_ROLE, "admin");
        adminValues.put(COLUMN_CREATED_AT, getCurrentDateTime());
        db.insert(TABLE_USERS, null, adminValues);
        
        // Clinic account
        ContentValues clinicValues = new ContentValues();
        clinicValues.put(COLUMN_USERNAME, "clinic");
        clinicValues.put(COLUMN_EMAIL, "clinic@vaccination.com");
        clinicValues.put(COLUMN_PASSWORD, "clinic123");
        clinicValues.put(COLUMN_FULL_NAME, "Phòng Khám Đa Khoa ABC");
        clinicValues.put(COLUMN_PHONE, "0287654321");
        clinicValues.put(COLUMN_DATE_OF_BIRTH, "2015-01-01");
        clinicValues.put(COLUMN_ADDRESS, "456 Lê Lợi, Quận 1, TP.HCM");
        clinicValues.put(COLUMN_ROLE, "clinic");
        clinicValues.put(COLUMN_CREATED_AT, getCurrentDateTime());
        db.insert(TABLE_USERS, null, clinicValues);
        
        // Citizen account (for testing)
        ContentValues citizenValues = new ContentValues();
        citizenValues.put(COLUMN_USERNAME, "citizen");
        citizenValues.put(COLUMN_EMAIL, "citizen@gmail.com");
        citizenValues.put(COLUMN_PASSWORD, "citizen123");
        citizenValues.put(COLUMN_FULL_NAME, "Nguyễn Văn A");
        citizenValues.put(COLUMN_PHONE, "0909999999");
        citizenValues.put(COLUMN_DATE_OF_BIRTH, "1995-05-15");
        citizenValues.put(COLUMN_ADDRESS, "789 Trần Hưng Đạo, Quận 5, TP.HCM");
        citizenValues.put(COLUMN_ROLE, "citizen");
        citizenValues.put(COLUMN_CREATED_AT, getCurrentDateTime());
        db.insert(TABLE_USERS, null, citizenValues);
    }

    // Đăng ký người dùng mới
    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_USERNAME, user.getUsername());
        values.put(COLUMN_EMAIL, user.getEmail());
        values.put(COLUMN_PASSWORD, user.getPassword()); // Trong thực tế nên hash
        values.put(COLUMN_FULL_NAME, user.getFullName());
        values.put(COLUMN_PHONE, user.getPhoneNumber());
        values.put(COLUMN_DATE_OF_BIRTH, user.getDateOfBirth());
        values.put(COLUMN_ADDRESS, user.getAddress());
        values.put(COLUMN_ROLE, user.getRole());
        values.put(COLUMN_CREATED_AT, getCurrentDateTime());

        try {
            long result = db.insert(TABLE_USERS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error registering user: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Đăng nhập
    public User loginUser(String usernameOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;

        String query = "SELECT * FROM " + TABLE_USERS + 
                      " WHERE (" + COLUMN_USERNAME + " = ? OR " + COLUMN_EMAIL + " = ?) " +
                      " AND " + COLUMN_PASSWORD + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{usernameOrEmail, usernameOrEmail, password});

        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
            user.setDateOfBirth(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_OF_BIRTH)));
            user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)));
            user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT)));
        }

        cursor.close();
        db.close();
        return user;
    }

    // Kiểm tra username hoặc email đã tồn tại
    public boolean isUsernameOrEmailExists(String username, String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT COUNT(*) FROM " + TABLE_USERS + 
                      " WHERE " + COLUMN_USERNAME + " = ? OR " + COLUMN_EMAIL + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{username, email});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        
        cursor.close();
        db.close();
        
        return count > 0;
    }

    // Tìm user theo email (cho chức năng quên mật khẩu)
    public User findUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;

        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)));
        }

        cursor.close();
        db.close();
        return user;
    }

    // Tạo token reset password
    public String createPasswordResetToken(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Xóa các token cũ của user này
        db.delete(TABLE_PASSWORD_RESET, COLUMN_USER_ID_FK + " = ?", new String[]{String.valueOf(userId)});
        
        // Tạo token mới
        String token = generateToken();
        String expiresAt = getExpirationTime();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID_FK, userId);
        values.put(COLUMN_TOKEN, token);
        values.put(COLUMN_EXPIRES_AT, expiresAt);
        values.put(COLUMN_USED, 0);
        
        db.insert(TABLE_PASSWORD_RESET, null, values);
        db.close();
        
        return token;
    }

    // Kiểm tra token reset password
    public boolean isValidResetToken(String token) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_PASSWORD_RESET + 
                      " WHERE " + COLUMN_TOKEN + " = ? AND " + COLUMN_USED + " = 0 " +
                      " AND " + COLUMN_EXPIRES_AT + " > ?";
        
        String currentTime = getCurrentDateTime();
        Cursor cursor = db.rawQuery(query, new String[]{token, currentTime});
        
        boolean isValid = cursor.getCount() > 0;
        
        cursor.close();
        db.close();
        
        return isValid;
    }

    // Reset password
    public boolean resetPassword(String token, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Lấy user_id từ token
        String query = "SELECT " + COLUMN_USER_ID_FK + " FROM " + TABLE_PASSWORD_RESET + 
                      " WHERE " + COLUMN_TOKEN + " = ? AND " + COLUMN_USED + " = 0";
        
        Cursor cursor = db.rawQuery(query, new String[]{token});
        
        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(0);
            
            // Cập nhật password
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD, newPassword);
            
            int updated = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", 
                                  new String[]{String.valueOf(userId)});
            
            // Đánh dấu token đã sử dụng
            ContentValues tokenValues = new ContentValues();
            tokenValues.put(COLUMN_USED, 1);
            db.update(TABLE_PASSWORD_RESET, tokenValues, COLUMN_TOKEN + " = ?", 
                     new String[]{token});
            
            cursor.close();
            db.close();
            
            return updated > 0;
        }
        
        cursor.close();
        db.close();
        return false;
    }

    // Lấy tất cả users (cho admin)
    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_USERS + " ORDER BY " + COLUMN_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)));
                user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
                user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)));
                user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT)));
                
                userList.add(user);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return userList;
    }

    // Helper methods
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getExpirationTime() {
        // Token hết hạn sau 1 giờ
        long expirationTime = System.currentTimeMillis() + (60 * 60 * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date(expirationTime));
    }

    private String generateToken() {
        // Tạo token ngẫu nhiên đơn giản
        return "RESET_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }

    // ========== PHƯƠNG THỨC QUẢN LÝ DỮ LIỆU CÁ NHÂN ==========

    // Thêm lịch hẹn mới cho user (old method)
    public boolean addAppointment(int userId, String date, String time, String vaccineType, 
                                 String location, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_APPOINTMENT_USER_ID, userId);
        values.put(COLUMN_APPOINTMENT_DATE, date);
        values.put(COLUMN_APPOINTMENT_TIME, time);
        values.put(COLUMN_VACCINE_TYPE, vaccineType);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_STATUS, "pending");
        values.put(COLUMN_NOTES, notes);
        values.put(COLUMN_CREATED_AT_APPOINTMENT, getCurrentDateTime());

        try {
            long result = db.insert(TABLE_APPOINTMENTS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding appointment: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Thêm lịch hẹn mới cho user (new method with Appointment object)
    public boolean addAppointment(Appointment appointment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_APPOINTMENT_USER_ID, appointment.getUserId());
        values.put(COLUMN_APPOINTMENT_DATE, appointment.getAppointmentDate());
        values.put(COLUMN_APPOINTMENT_TIME, appointment.getAppointmentTime());
        values.put(COLUMN_VACCINE_TYPE, appointment.getVaccineName());
        values.put(COLUMN_LOCATION, appointment.getLocation());
        values.put(COLUMN_STATUS, appointment.getStatus());
        values.put(COLUMN_NOTES, appointment.getNotes());
        values.put(COLUMN_CREATED_AT_APPOINTMENT, appointment.getCreatedAt());

        try {
            long result = db.insert(TABLE_APPOINTMENTS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding appointment: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả lịch hẹn của user
    public List<Appointment> getUserAppointments(int userId) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS + 
                      " WHERE " + COLUMN_APPOINTMENT_USER_ID + " = ? " +
                      " ORDER BY " + COLUMN_APPOINTMENT_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
                appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
                appointment.setAppointmentDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
                appointment.setAppointmentTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
                appointment.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_TYPE)));
                appointment.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                appointment.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)));
                appointment.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_APPOINTMENT)));
                
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return appointments;
    }

    // Thêm hồ sơ tiêm chủng cho user
    public boolean addVaccinationRecord(int userId, String vaccineName, String vaccinationDate,
                                       String batchNumber, int doseNumber, int totalDoses,
                                       String nextDoseDate, String doctorName, String sideEffects) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_RECORD_USER_ID, userId);
        values.put(COLUMN_VACCINE_NAME, vaccineName);
        values.put(COLUMN_VACCINATION_DATE, vaccinationDate);
        values.put(COLUMN_RECORD_BATCH_NUMBER, batchNumber);
        values.put(COLUMN_DOSE_NUMBER, doseNumber);
        values.put(COLUMN_TOTAL_DOSES, totalDoses);
        values.put(COLUMN_NEXT_DOSE_DATE, nextDoseDate);
        values.put(COLUMN_DOCTOR_NAME, doctorName);
        values.put(COLUMN_SIDE_EFFECTS, sideEffects);
        values.put(COLUMN_CREATED_AT_RECORD, getCurrentDateTime());

        try {
            long result = db.insert(TABLE_VACCINATION_RECORDS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding vaccination record: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả hồ sơ tiêm chủng của user
    public List<VaccinationRecord> getUserVaccinationRecords(int userId) {
        List<VaccinationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_VACCINATION_RECORDS + 
                      " WHERE " + COLUMN_RECORD_USER_ID + " = ? " +
                      " ORDER BY " + COLUMN_VACCINATION_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                VaccinationRecord record = new VaccinationRecord();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)));
                record.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                record.setVaccinationDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINATION_DATE)));
                record.setBatchNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_BATCH_NUMBER)));
                record.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOSE_NUMBER)));
                record.setTotalDoses(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_DOSES)));
                record.setNextDoseDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NEXT_DOSE_DATE)));
                record.setDoctorName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_NAME)));
                record.setSideEffects(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIDE_EFFECTS)));
                
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }

    // Thêm chứng chỉ tiêm chủng cho user
    public boolean addCertificate(int userId, String certificateNumber, String issueDate,
                                 String expiryDate, String issuingAuthority, String qrCode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_CERTIFICATE_USER_ID, userId);
        values.put(COLUMN_CERTIFICATE_NUMBER, certificateNumber);
        values.put(COLUMN_ISSUE_DATE, issueDate);
        values.put(COLUMN_EXPIRY_DATE, expiryDate);
        values.put(COLUMN_ISSUING_AUTHORITY, issuingAuthority);
        values.put(COLUMN_QR_CODE, qrCode);
        values.put(COLUMN_CREATED_AT_CERTIFICATE, getCurrentDateTime());

        try {
            long result = db.insert(TABLE_CERTIFICATES, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding certificate: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả chứng chỉ của user
    public List<Certificate> getUserCertificates(int userId) {
        List<Certificate> certificates = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_CERTIFICATES + 
                      " WHERE " + COLUMN_CERTIFICATE_USER_ID + " = ? " +
                      " ORDER BY " + COLUMN_ISSUE_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                Certificate certificate = new Certificate();
                certificate.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CERTIFICATE_ID)));
                certificate.setCertificateNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CERTIFICATE_NUMBER)));
                certificate.setIssueDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUE_DATE)));
                certificate.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE)));
                certificate.setIssuingAuthority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUING_AUTHORITY)));
                certificate.setQrCode(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QR_CODE)));
                
                certificates.add(certificate);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return certificates;
    }

    // Thêm thông báo cho user (old method)
    public boolean addNotification(int userId, String title, String message, String type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NOTIFICATION_USER_ID, userId);
        values.put(COLUMN_NOTIFICATION_TITLE, title);
        values.put(COLUMN_NOTIFICATION_MESSAGE, message);
        values.put(COLUMN_NOTIFICATION_TYPE, type);
        values.put(COLUMN_NOTIFICATION_READ, 0);
        values.put(COLUMN_CREATED_AT_NOTIFICATION, getCurrentDateTime());

        try {
            long result = db.insert(TABLE_NOTIFICATIONS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding notification: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Thêm thông báo cho user (new method with Notification object)
    public boolean addNotification(Notification notification) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NOTIFICATION_USER_ID, notification.getUserId());
        values.put(COLUMN_NOTIFICATION_TITLE, notification.getTitle());
        values.put(COLUMN_NOTIFICATION_MESSAGE, notification.getMessage());
        values.put(COLUMN_NOTIFICATION_TYPE, notification.getType());
        values.put(COLUMN_NOTIFICATION_READ, notification.isRead() ? 1 : 0);
        values.put(COLUMN_CREATED_AT_NOTIFICATION, notification.getCreatedAt());

        try {
            long result = db.insert(TABLE_NOTIFICATIONS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding notification: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả thông báo của user
    public List<Notification> getUserNotifications(int userId) {
        List<Notification> notifications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_NOTIFICATIONS + 
                      " WHERE " + COLUMN_NOTIFICATION_USER_ID + " = ? " +
                      " ORDER BY " + COLUMN_CREATED_AT_NOTIFICATION + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                Notification notification = new Notification();
                notification.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIFICATION_ID)));
                notification.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIFICATION_TITLE)));
                notification.setMessage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIFICATION_MESSAGE)));
                notification.setType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIFICATION_TYPE)));
                notification.setRead(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIFICATION_READ)) == 1);
                notification.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_NOTIFICATION)));
                
                notifications.add(notification);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return notifications;
    }

    // Đánh dấu thông báo đã đọc
    public boolean markNotificationAsRead(int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTIFICATION_READ, 1);
        
        int result = db.update(TABLE_NOTIFICATIONS, values, COLUMN_NOTIFICATION_ID + " = ?", 
                              new String[]{String.valueOf(notificationId)});
        db.close();
        
        return result > 0;
    }

    // Lấy số lượng thông báo chưa đọc
    public int getUnreadNotificationCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT COUNT(*) FROM " + TABLE_NOTIFICATIONS + 
                      " WHERE " + COLUMN_NOTIFICATION_USER_ID + " = ? AND " + COLUMN_NOTIFICATION_READ + " = 0";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        
        cursor.close();
        db.close();
        
        return count;
    }

    // Cập nhật trạng thái lịch hẹn
    public boolean updateAppointmentStatus(int appointmentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APPOINTMENT_STATUS, status);
        
        int result = db.update(TABLE_APPOINTMENTS, values, COLUMN_APPOINTMENT_ID + " = ?", 
                              new String[]{String.valueOf(appointmentId)});
        db.close();
        
        return result > 0;
    }

    // Kiểm tra thông tin đăng nhập
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + 
                      " WHERE " + COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Cập nhật mật khẩu user
    public boolean updateUserPassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        
        try {
            int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            return result > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating password: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Cập nhật vaccine
    public boolean updateVaccine(Vaccine vaccine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_VACCINE_NAME, vaccine.getName());
        values.put(COLUMN_VACCINE_DESCRIPTION, vaccine.getDescription());
        values.put(COLUMN_VACCINE_MANUFACTURER, vaccine.getManufacturer());
        values.put(COLUMN_VACCINE_STOCK, vaccine.getStockQuantity());
        values.put(COLUMN_VACCINE_PRICE, vaccine.getPrice());
        
        try {
            int result = db.update(TABLE_VACCINES, values, COLUMN_VACCINE_ID + " = ?", 
                    new String[]{String.valueOf(vaccine.getId())});
            return result > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating vaccine: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Thêm vaccine mới
    public boolean addVaccine(Vaccine vaccine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_VACCINE_NAME, vaccine.getName());
        values.put(COLUMN_VACCINE_DESCRIPTION, vaccine.getDescription());
        values.put(COLUMN_VACCINE_MANUFACTURER, vaccine.getManufacturer());
        values.put(COLUMN_VACCINE_STOCK, vaccine.getStockQuantity());
        values.put(COLUMN_VACCINE_PRICE, vaccine.getPrice());
        values.put(COLUMN_CREATED_AT_VACCINE, getCurrentDateTime());
        
        try {
            long result = db.insert(TABLE_VACCINES, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding vaccine: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả vaccine
    public List<Vaccine> getAllVaccines() {
        List<Vaccine> vaccines = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        // Kiểm tra xem bảng vaccines có tồn tại không
        Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='" + TABLE_VACCINES + "'", null);
        if (cursor.getCount() == 0) {
            cursor.close();
            // Tạo bảng vaccines nếu chưa tồn tại
            createVaccinesTable(db);
        } else {
            cursor.close();
        }
        
        String query = "SELECT * FROM " + TABLE_VACCINES + " ORDER BY " + COLUMN_CREATED_AT_VACCINE + " DESC";
        cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                Vaccine vaccine = new Vaccine();
                vaccine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_ID)));
                vaccine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                vaccine.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_DESCRIPTION)));
                vaccine.setManufacturer(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_MANUFACTURER)));
                vaccine.setStockQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_STOCK)));
                vaccine.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_PRICE)));
                vaccine.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_VACCINE)));
                
                vaccines.add(vaccine);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return vaccines;
    }

    // Lấy vaccine theo tên
    public Vaccine getVaccineByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_VACCINES + " WHERE " + COLUMN_VACCINE_NAME + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{name});
        Vaccine vaccine = null;
        
        if (cursor.moveToFirst()) {
            vaccine = new Vaccine();
            vaccine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_ID)));
            vaccine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
            vaccine.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_DESCRIPTION)));
            vaccine.setManufacturer(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_MANUFACTURER)));
            vaccine.setStockQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_STOCK)));
            vaccine.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_PRICE)));
            vaccine.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_VACCINE)));
        }
        
        cursor.close();
        db.close();
        return vaccine;
    }

    // Xóa tất cả dữ liệu của user (khi xóa tài khoản)
    public boolean deleteUserData(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            // Xóa theo thứ tự để tránh lỗi foreign key
            db.delete(TABLE_NOTIFICATIONS, COLUMN_NOTIFICATION_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            db.delete(TABLE_CERTIFICATES, COLUMN_CERTIFICATE_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            db.delete(TABLE_VACCINATION_RECORDS, COLUMN_RECORD_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            db.delete(TABLE_APPOINTMENTS, COLUMN_APPOINTMENT_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            db.delete(TABLE_PASSWORD_RESET, COLUMN_USER_ID_FK + " = ?", new String[]{String.valueOf(userId)});
            db.delete(TABLE_USERS, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            
            return true;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting user data: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    private void createVaccinesTable(SQLiteDatabase db) {
        String createVaccinesTable = "CREATE TABLE " + TABLE_VACCINES + " (" +
                COLUMN_VACCINE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_VACCINE_NAME + " TEXT NOT NULL, " +
                COLUMN_VACCINE_DESCRIPTION + " TEXT, " +
                COLUMN_VACCINE_MANUFACTURER + " TEXT, " +
                COLUMN_VACCINE_STOCK + " INTEGER DEFAULT 0, " +
                COLUMN_VACCINE_PRICE + " REAL DEFAULT 0.0, " +
                COLUMN_CREATED_AT_VACCINE + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createVaccinesTable);
    }

    // ==================== VACCINATION CENTER MANAGEMENT ====================
    
    public long addVaccinationCenter(VaccinationCenter center) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_CENTER_NAME, center.getName());
        values.put(COLUMN_CENTER_ADDRESS, center.getAddress());
        values.put(COLUMN_CENTER_DISTRICT, center.getDistrict());
        values.put(COLUMN_CENTER_PHONE, center.getPhone());
        values.put(COLUMN_CENTER_HOURS, center.getOperatingHours());
        values.put(COLUMN_CENTER_CAPACITY, center.getDailyCapacity());
        values.put(COLUMN_CENTER_ACTIVE, center.isActive() ? 1 : 0);
        values.put(COLUMN_CREATED_AT_CENTER, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        
        long id = db.insert(TABLE_CENTERS, null, values);
        db.close();
        return id;
    }
    
    public List<VaccinationCenter> getAllCenters() {
        List<VaccinationCenter> centers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_CENTERS + " ORDER BY " + COLUMN_CENTER_NAME;
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                VaccinationCenter center = new VaccinationCenter();
                center.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CENTER_ID)));
                center.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_NAME)));
                center.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_ADDRESS)));
                center.setDistrict(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_DISTRICT)));
                center.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_PHONE)));
                center.setOperatingHours(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_HOURS)));
                center.setDailyCapacity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CENTER_CAPACITY)));
                center.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CENTER_ACTIVE)) == 1);
                centers.add(center);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return centers;
    }

    // ==================== TIME SLOT MANAGEMENT ====================
    
    public long addTimeSlot(TimeSlot slot) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_SLOT_CENTER_ID, slot.getCenterId());
        values.put(COLUMN_SLOT_DATE, slot.getDate());
        values.put(COLUMN_SLOT_TIME, slot.getTimeRange());
        values.put(COLUMN_SLOT_CAPACITY, slot.getCapacity());
        values.put(COLUMN_SLOT_BOOKED, slot.getBookedCount());
        
        long id = db.insert(TABLE_TIME_SLOTS, null, values);
        db.close();
        return id;
    }
    
    public List<TimeSlot> getAvailableSlots(int centerId, String date) {
        List<TimeSlot> slots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_TIME_SLOTS + 
                       " WHERE " + COLUMN_SLOT_CENTER_ID + " = ? AND " +
                       COLUMN_SLOT_DATE + " = ? AND " +
                       COLUMN_SLOT_BOOKED + " < " + COLUMN_SLOT_CAPACITY +
                       " ORDER BY " + COLUMN_SLOT_TIME;
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(centerId), date});
        
        if (cursor.moveToFirst()) {
            do {
                TimeSlot slot = new TimeSlot();
                slot.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_ID)));
                slot.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_CENTER_ID)));
                slot.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SLOT_DATE)));
                slot.setTimeRange(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SLOT_TIME)));
                slot.setCapacity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_CAPACITY)));
                slot.setBookedCount(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_BOOKED)));
                slots.add(slot);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return slots;
    }
    
    public boolean bookSlot(int slotId) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        db.execSQL("UPDATE " + TABLE_TIME_SLOTS + 
                   " SET " + COLUMN_SLOT_BOOKED + " = " + COLUMN_SLOT_BOOKED + " + 1" +
                   " WHERE " + COLUMN_SLOT_ID + " = ?", 
                   new String[]{String.valueOf(slotId)});
        
        db.close();
        return true;
    }

    // ==================== CAMPAIGN MANAGEMENT ====================
    
    public long addCampaign(Campaign campaign) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_CAMPAIGN_NAME, campaign.getName());
        values.put(COLUMN_CAMPAIGN_DESC, campaign.getDescription());
        values.put(COLUMN_CAMPAIGN_VACCINE, campaign.getVaccineType());
        values.put(COLUMN_CAMPAIGN_START, campaign.getStartDate());
        values.put(COLUMN_CAMPAIGN_END, campaign.getEndDate());
        values.put(COLUMN_CAMPAIGN_TARGET, campaign.getTargetGroup());
        values.put(COLUMN_CAMPAIGN_GOAL, campaign.getTargetGoal());
        values.put(COLUMN_CAMPAIGN_CURRENT, campaign.getCurrentCount());
        values.put(COLUMN_CAMPAIGN_STATUS, campaign.getStatus());
        values.put(COLUMN_CAMPAIGN_CREATED_BY, campaign.getCreatedBy());
        values.put(COLUMN_CREATED_AT_CAMPAIGN, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        
        long id = db.insert(TABLE_CAMPAIGNS, null, values);
        db.close();
        return id;
    }
    
    public List<Campaign> getActiveCampaigns() {
        List<Campaign> campaigns = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_CAMPAIGNS + 
                       " WHERE " + COLUMN_CAMPAIGN_STATUS + " = 'active'" +
                       " ORDER BY " + COLUMN_CAMPAIGN_START + " DESC";
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                Campaign campaign = new Campaign();
                campaign.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_ID)));
                campaign.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_NAME)));
                campaign.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_DESC)));
                campaign.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_VACCINE)));
                campaign.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_START)));
                campaign.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_END)));
                campaign.setTargetGroup(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_TARGET)));
                campaign.setTargetGoal(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_GOAL)));
                campaign.setCurrentCount(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_CURRENT)));
                campaign.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPAIGN_STATUS)));
                campaigns.add(campaign);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return campaigns;
    }

    // ==================== VACCINE BATCH MANAGEMENT ====================
    
    public long addVaccineBatch(VaccineBatch batch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_BATCH_VACCINE_ID, batch.getVaccineId());
        values.put(COLUMN_BATCH_NUMBER, batch.getBatchNumber());
        values.put(COLUMN_BATCH_QUANTITY, batch.getQuantity());
        values.put(COLUMN_BATCH_RECEIVED, batch.getReceivedDate());
        values.put(COLUMN_BATCH_EXPIRY, batch.getExpiryDate());
        values.put(COLUMN_BATCH_CENTER_ID, batch.getCenterId());
        values.put(COLUMN_BATCH_USED, batch.getUsedQuantity());
        values.put(COLUMN_BATCH_WASTED, batch.getWastedQuantity());
        values.put(COLUMN_BATCH_STATUS, "available");
        values.put(COLUMN_CREATED_AT_BATCH, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        
        long id = db.insert(TABLE_BATCHES, null, values);
        db.close();
        return id;
    }
    
    public List<VaccineBatch> getAllBatches() {
        List<VaccineBatch> batches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT b.*, v." + COLUMN_VACCINE_NAME + ", c." + COLUMN_CENTER_NAME +
                       " FROM " + TABLE_BATCHES + " b" +
                       " LEFT JOIN " + TABLE_VACCINES + " v ON b." + COLUMN_BATCH_VACCINE_ID + " = v." + COLUMN_VACCINE_ID +
                       " LEFT JOIN " + TABLE_CENTERS + " c ON b." + COLUMN_BATCH_CENTER_ID + " = c." + COLUMN_CENTER_ID +
                       " ORDER BY b." + COLUMN_BATCH_EXPIRY;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                VaccineBatch batch = new VaccineBatch();
                batch.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_ID)));
                batch.setVaccineId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_VACCINE_ID)));
                batch.setBatchNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATCH_NUMBER)));
                batch.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_QUANTITY)));
                batch.setReceivedDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATCH_RECEIVED)));
                batch.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BATCH_EXPIRY)));
                batch.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_CENTER_ID)));
                batch.setUsedQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_USED)));
                batch.setWastedQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BATCH_WASTED)));
                batch.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                batch.setCenterName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_NAME)));
                batches.add(batch);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return batches;
    }
    
    public boolean updateBatchUsage(int batchId, int usedCount, int wastedCount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_BATCH_USED, usedCount);
        values.put(COLUMN_BATCH_WASTED, wastedCount);
        
        int rows = db.update(TABLE_BATCHES, values, COLUMN_BATCH_ID + " = ?", 
                            new String[]{String.valueOf(batchId)});
        db.close();
        return rows > 0;
    }

    // ==================== WAITING LIST MANAGEMENT ====================
    
    public long addToWaitingList(WaitingList waiting) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_WAIT_USER_ID, waiting.getUserId());
        values.put(COLUMN_WAIT_VACCINE, waiting.getVaccineType());
        values.put(COLUMN_WAIT_CENTER_ID, waiting.getCenterId());
        values.put(COLUMN_WAIT_PREFERRED_DATE, waiting.getPreferredDate());
        values.put(COLUMN_WAIT_PRIORITY, waiting.getPriorityScore());
        values.put(COLUMN_WAIT_STATUS, waiting.getStatus());
        
        long id = db.insert(TABLE_WAITING_LIST, null, values);
        db.close();
        return id;
    }
    
    public List<WaitingList> getWaitingListByPriority() {
        List<WaitingList> waitingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT w.*, u." + COLUMN_FULL_NAME + ", c." + COLUMN_CENTER_NAME +
                       " FROM " + TABLE_WAITING_LIST + " w" +
                       " JOIN " + TABLE_USERS + " u ON w." + COLUMN_WAIT_USER_ID + " = u." + COLUMN_USER_ID +
                       " LEFT JOIN " + TABLE_CENTERS + " c ON w." + COLUMN_WAIT_CENTER_ID + " = c." + COLUMN_CENTER_ID +
                       " WHERE w." + COLUMN_WAIT_STATUS + " = 'waiting'" +
                       " ORDER BY w." + COLUMN_WAIT_PRIORITY + " DESC, w." + COLUMN_CREATED_AT_WAITING;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                WaitingList waiting = new WaitingList();
                waiting.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAIT_ID)));
                waiting.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAIT_USER_ID)));
                waiting.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAIT_VACCINE)));
                waiting.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAIT_CENTER_ID)));
                waiting.setPreferredDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAIT_PREFERRED_DATE)));
                waiting.setPriorityScore(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAIT_PRIORITY)));
                waiting.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAIT_STATUS)));
                waiting.setUserName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)));
                waiting.setCenterName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CENTER_NAME)));
                waitingList.add(waiting);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return waitingList;
    }
    
    public boolean updateWaitingListStatus(int waitingId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_WAIT_STATUS, status);
        
        int rows = db.update(TABLE_WAITING_LIST, values, COLUMN_WAIT_ID + " = ?", 
                            new String[]{String.valueOf(waitingId)});
        db.close();
        return rows > 0;
    }

    // ==================== QR CHECK-IN ====================
    // Note: updateAppointmentStatus already exists at line 980
    
    public Appointment getAppointmentById(int appointmentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS + " WHERE " + COLUMN_APPOINTMENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(appointmentId)});
        
        Appointment appointment = null;
        if (cursor.moveToFirst()) {
            appointment = new Appointment();
            appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
            appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
            appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
            appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
            appointment.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_TYPE)));
            appointment.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
            appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
        }
        
        cursor.close();
        db.close();
        return appointment;
    }

    // ==================== ANALYTICS ====================
    
    public int getVaccinationCount(String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT COUNT(*) FROM " + TABLE_VACCINATION_RECORDS +
                       " WHERE " + COLUMN_VACCINATION_DATE + " BETWEEN ? AND ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{startDate, endDate});
        int count = 0;
        
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        db.close();
        return count;
    }
    
    public double getNoShowRate(String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String totalQuery = "SELECT COUNT(*) FROM " + TABLE_APPOINTMENTS +
                           " WHERE " + COLUMN_APPOINTMENT_DATE + " BETWEEN ? AND ?";
        
        String noShowQuery = "SELECT COUNT(*) FROM " + TABLE_APPOINTMENTS +
                            " WHERE " + COLUMN_APPOINTMENT_DATE + " BETWEEN ? AND ?" +
                            " AND " + COLUMN_STATUS + " = 'no_show'";
        
        Cursor totalCursor = db.rawQuery(totalQuery, new String[]{startDate, endDate});
        Cursor noShowCursor = db.rawQuery(noShowQuery, new String[]{startDate, endDate});
        
        int total = 0, noShow = 0;
        
        if (totalCursor.moveToFirst()) total = totalCursor.getInt(0);
        if (noShowCursor.moveToFirst()) noShow = noShowCursor.getInt(0);
        
        totalCursor.close();
        noShowCursor.close();
        db.close();
        
        return total > 0 ? (noShow * 100.0 / total) : 0;
    }
    
    // ==================== ADDITIONAL HELPER METHODS ====================
    
    public List<Appointment> getAppointmentsByDate(String date) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS + 
                       " WHERE " + COLUMN_APPOINTMENT_DATE + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{date});
        
        if (cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
                appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
                appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
                appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
                appointment.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_TYPE)));
                appointment.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return appointments;
    }
    
    public List<VaccinationRecord> getRecordsWithUpcomingDoses(String startDate, String endDate) {
        List<VaccinationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_VACCINATION_RECORDS +
                       " WHERE " + COLUMN_NEXT_DOSE_DATE + " BETWEEN ? AND ?" +
                       " AND " + COLUMN_DOSE_NUMBER + " < " + COLUMN_TOTAL_DOSES;
        
        Cursor cursor = db.rawQuery(query, new String[]{startDate, endDate});
        
        if (cursor.moveToFirst()) {
            do {
                VaccinationRecord record = new VaccinationRecord();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)));
                record.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_USER_ID)));
                record.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                record.setVaccinationDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINATION_DATE)));
                record.setBatchNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_BATCH_NUMBER)));
                record.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOSE_NUMBER)));
                record.setTotalDoses(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_DOSES)));
                record.setNextDoseDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NEXT_DOSE_DATE)));
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }
    
    public List<VaccinationRecord> getVaccinationRecordsByDate(String date) {
        List<VaccinationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_VACCINATION_RECORDS +
                       " WHERE " + COLUMN_VACCINATION_DATE + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{date});
        
        if (cursor.moveToFirst()) {
            do {
                VaccinationRecord record = new VaccinationRecord();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)));
                record.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_USER_ID)));
                record.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                record.setVaccinationDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINATION_DATE)));
                record.setBatchNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_BATCH_NUMBER)));
                record.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOSE_NUMBER)));
                record.setTotalDoses(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_DOSES)));
                record.setNextDoseDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NEXT_DOSE_DATE)));
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }
    
    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
            user.setDateOfBirth(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_OF_BIRTH)));
            user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)));
        }
        
        cursor.close();
        db.close();
        return user;
    }
    
    public List<VaccinationRecord> getVaccinationRecordsByUserId(int userId) {
        List<VaccinationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_VACCINATION_RECORDS +
                       " WHERE " + COLUMN_RECORD_USER_ID + " = ?" +
                       " ORDER BY " + COLUMN_VACCINATION_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                VaccinationRecord record = new VaccinationRecord();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)));
                record.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_USER_ID)));
                record.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINE_NAME)));
                record.setVaccinationDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VACCINATION_DATE)));
                record.setBatchNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_BATCH_NUMBER)));
                record.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOSE_NUMBER)));
                record.setTotalDoses(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_DOSES)));
                record.setNextDoseDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NEXT_DOSE_DATE)));
                record.setDoctorName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_NAME)));
                record.setSideEffects(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIDE_EFFECTS)));
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }
    
    public Certificate getCertificateByUserId(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_CERTIFICATES +
                       " WHERE " + COLUMN_CERTIFICATE_USER_ID + " = ?" +
                       " ORDER BY " + COLUMN_ISSUE_DATE + " DESC LIMIT 1";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        Certificate certificate = null;
        if (cursor.moveToFirst()) {
            certificate = new Certificate();
            certificate.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CERTIFICATE_ID)));
            certificate.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CERTIFICATE_USER_ID)));
            certificate.setCertificateNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CERTIFICATE_NUMBER)));
            certificate.setIssueDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUE_DATE)));
            certificate.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE)));
            certificate.setIssuingAuthority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUING_AUTHORITY)));
            certificate.setQrCode(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QR_CODE)));
        }
        
        cursor.close();
        db.close();
        return certificate;
    }
    
    // ==================== CLINIC-SPECIFIC METHODS ====================
    
    public int getTotalVaccinationRecords() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_VACCINATION_RECORDS;
        Cursor cursor = db.rawQuery(query, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
    
    public List<Appointment> getUpcomingAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS +
                       " WHERE " + COLUMN_APPOINTMENT_DATE + " >= ? AND " +
                       COLUMN_APPOINTMENT_STATUS + " IN ('pending', 'confirmed')" +
                       " ORDER BY " + COLUMN_APPOINTMENT_DATE + ", " + COLUMN_APPOINTMENT_TIME;
        
        Cursor cursor = db.rawQuery(query, new String[]{today});
        
        if (cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
                appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
                appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
                appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_STATUS)));
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return appointments;
    }
    
    public List<Appointment> getAppointmentsByStatus(String status) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS +
                       " WHERE " + COLUMN_APPOINTMENT_STATUS + " = ?" +
                       " ORDER BY " + COLUMN_APPOINTMENT_DATE + " DESC, " + COLUMN_APPOINTMENT_TIME;
        
        Cursor cursor = db.rawQuery(query, new String[]{status});
        
        if (cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
                appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
                appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
                appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_STATUS)));
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return appointments;
    }
    
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_APPOINTMENTS +
                       " ORDER BY " + COLUMN_APPOINTMENT_DATE + " DESC, " + COLUMN_APPOINTMENT_TIME;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
                appointment.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_USER_ID)));
                appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_DATE)));
                appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_TIME)));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_STATUS)));
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return appointments;
    }
    
    public List<TimeSlot> getAllTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_TIME_SLOTS +
                       " ORDER BY " + COLUMN_SLOT_DATE + ", " + COLUMN_SLOT_TIME;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                TimeSlot slot = new TimeSlot();
                slot.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_ID)));
                slot.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_CENTER_ID)));
                slot.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SLOT_DATE)));
                slot.setTimeSlot(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SLOT_TIME)));
                slot.setMaxCapacity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_MAX)));
                slot.setCurrentBookings(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_CURRENT)));
                slot.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SLOT_ACTIVE)) == 1);
                slots.add(slot);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return slots;
    }
    
    public List<WaitingList> getAllWaitingList() {
        List<WaitingList> entries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_WAITING_LIST +
                       " ORDER BY " + COLUMN_WAITING_PRIORITY + " DESC, " + COLUMN_CREATED_AT_WAITING;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                WaitingList entry = new WaitingList();
                entry.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_ID)));
                entry.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_USER_ID)));
                entry.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_VACCINE_TYPE)));
                entry.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_CENTER_ID)));
                entry.setPriorityScore(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_PRIORITY)));
                entry.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_STATUS)));
                entry.setAddedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_WAITING)));
                entries.add(entry);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return entries;
    }
    
    public List<WaitingList> getHighPriorityWaitingList() {
        List<WaitingList> entries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_WAITING_LIST +
                       " WHERE " + COLUMN_WAITING_PRIORITY + " >= 5" +
                       " ORDER BY " + COLUMN_WAITING_PRIORITY + " DESC, " + COLUMN_CREATED_AT_WAITING;
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                WaitingList entry = new WaitingList();
                entry.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_ID)));
                entry.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_USER_ID)));
                entry.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_VACCINE_TYPE)));
                entry.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_CENTER_ID)));
                entry.setPriorityScore(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_PRIORITY)));
                entry.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_STATUS)));
                entry.setAddedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_WAITING)));
                entries.add(entry);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return entries;
    }
    
    public List<WaitingList> getWaitingListByStatus(String status) {
        List<WaitingList> entries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_WAITING_LIST +
                       " WHERE " + COLUMN_WAITING_STATUS + " = ?" +
                       " ORDER BY " + COLUMN_WAITING_PRIORITY + " DESC, " + COLUMN_CREATED_AT_WAITING;
        
        Cursor cursor = db.rawQuery(query, new String[]{status});
        
        if (cursor.moveToFirst()) {
            do {
                WaitingList entry = new WaitingList();
                entry.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_ID)));
                entry.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_USER_ID)));
                entry.setVaccineType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_VACCINE_TYPE)));
                entry.setCenterId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_CENTER_ID)));
                entry.setPriorityScore(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WAITING_PRIORITY)));
                entry.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAITING_STATUS)));
                entry.setAddedAt(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT_WAITING)));
                entries.add(entry);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return entries;
    }
    
    // ==================== ADDITIONAL CRUD METHODS ====================
    
    public int updateWaitingList(WaitingList entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_WAITING_STATUS, entry.getStatus());
        values.put(COLUMN_WAITING_PRIORITY, entry.getPriorityScore());
        
        int rows = db.update(TABLE_WAITING_LIST, values, COLUMN_WAITING_ID + " = ?", 
                            new String[]{String.valueOf(entry.getId())});
        db.close();
        return rows;
    }
    
    public int updateTimeSlot(TimeSlot slot) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_SLOT_MAX, slot.getCapacity());
        values.put(COLUMN_SLOT_CURRENT, slot.getBookedCount());
        values.put(COLUMN_SLOT_ACTIVE, slot.isAvailable() ? 1 : 0);
        
        int rows = db.update(TABLE_TIME_SLOTS, values, COLUMN_SLOT_ID + " = ?", 
                            new String[]{String.valueOf(slot.getId())});
        db.close();
        return rows;
    }
    
    public int deleteTimeSlot(int slotId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TIME_SLOTS, COLUMN_SLOT_ID + " = ?", 
                            new String[]{String.valueOf(slotId)});
        db.close();
        return rows;
    }
    
    public int deleteVaccineBatch(int batchId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BATCHES, COLUMN_BATCH_ID + " = ?", 
                            new String[]{String.valueOf(batchId)});
        db.close();
        return rows;
    }
    
    public int updateVaccineBatch(VaccineBatch batch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_BATCH_USED, batch.getUsedQuantity());
        values.put(COLUMN_BATCH_WASTED, batch.getWastedQuantity());
        
        int rows = db.update(TABLE_BATCHES, values, COLUMN_BATCH_ID + " = ?", 
                            new String[]{String.valueOf(batch.getId())});
        db.close();
        return rows;
    }
    
}
