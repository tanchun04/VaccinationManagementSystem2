package com.example.vaccinationmanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

public class ThemeManager {
    
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_SYSTEM = "system";
    
    private static final String PREF_THEME = "theme_preference";
    private static final String PREF_THEME_KEY = "selected_theme";
    
    private Context context;
    private SharedPreferences prefs;
    
    public ThemeManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE);
    }
    
    public String getCurrentTheme() {
        return prefs.getString(PREF_THEME_KEY, THEME_SYSTEM);
    }
    
    public void setTheme(String theme) {
        prefs.edit().putString(PREF_THEME_KEY, theme).apply();
    }
    
    public boolean isDarkMode() {
        String theme = getCurrentTheme();
        
        if (THEME_DARK.equals(theme)) {
            return true;
        } else if (THEME_LIGHT.equals(theme)) {
            return false;
        } else {
            // System theme
            int nightModeFlags = context.getResources().getConfiguration().uiMode & 
                                Configuration.UI_MODE_NIGHT_MASK;
            return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        }
    }
    
    public int getThemeResource() {
        String theme = getCurrentTheme();
        
        switch (theme) {
            case THEME_DARK:
                return R.style.Theme_VaccinationManagementSystem;
            case THEME_LIGHT:
                return R.style.Theme_VaccinationManagementSystem;
            default:
                return R.style.Theme_VaccinationManagementSystem;
        }
    }
    
    public void applyTheme() {
        String theme = getCurrentTheme();
        // This would be called in onCreate of activities
        // context.setTheme(getThemeResource());
    }
}
