package com.example.vaccinationmanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "VaccinationSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_FULL_NAME, user.getFullName());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_ROLE, user.getRole());
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(pref.getInt(KEY_USER_ID, 0));
        user.setUsername(pref.getString(KEY_USERNAME, ""));
        user.setFullName(pref.getString(KEY_FULL_NAME, ""));
        user.setEmail(pref.getString(KEY_EMAIL, ""));
        user.setRole(pref.getString(KEY_ROLE, "user"));
        return user;
    }

    public void updateUserInfo(User user) {
        editor.putString(KEY_FULL_NAME, user.getFullName());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.commit();
    }

    public boolean isAdmin() {
        String role = pref.getString(KEY_ROLE, "user");
        return "admin".equals(role);
    }

    public boolean isClinic() {
        String role = pref.getString(KEY_ROLE, "user");
        return "clinic".equals(role);
    }

    public boolean isCitizen() {
        String role = pref.getString(KEY_ROLE, "user");
        return "citizen".equals(role) || "user".equals(role);
    }

    public String getRole() {
        return pref.getString(KEY_ROLE, "user");
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, 0);
    }

    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }

    public String getFullName() {
        return pref.getString(KEY_FULL_NAME, "");
    }

    public void logout() {
        editor.clear();
        editor.commit();
    }
}
