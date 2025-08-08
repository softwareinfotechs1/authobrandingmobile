package com.autobranding.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsManager {
    
    private static final String PREF_NAME = "AutoBrandingPrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_TOKEN = "user_token";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_SUBSCRIPTION_EXPIRES = "subscription_expires";
    private static final String KEY_SUBSCRIPTION_ACTIVE = "subscription_active";
    private static final String KEY_SMS_FREQUENCY = "sms_frequency";
    private static final String KEY_DEFAULT_TEMPLATE = "default_template";
    private static final String KEY_DEFAULT_TEMPLATE_ID = "default_template_id";

    private static final String KEY_SERVICE_ENABLED = "service_enabled";
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    
    public SharedPrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }
    
    // Login status
    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }
    
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setServiceEnabled(boolean isServiceEnabled) {
        editor.putBoolean(KEY_SERVICE_ENABLED, isServiceEnabled);
        editor.apply();
    }

    public boolean isServiceEnabled() {
        return sharedPreferences.getBoolean(KEY_SERVICE_ENABLED, false);
    }

    // User token
    public void setUserToken(String token) {
        editor.putString(KEY_USER_TOKEN, token);
        editor.apply();
    }
    
    public String getUserToken() {
        return sharedPreferences.getString(KEY_USER_TOKEN, "");
    }
    
    // User name
    public void setUserName(String name) {
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }
    
    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, "");
    }
    
    // User email
    public void setUserEmail(String email) {
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }
    
    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, "");
    }
    
    // Subscription
    public void setSubscriptionExpires(String expiresAt) {
        editor.putString(KEY_SUBSCRIPTION_EXPIRES, expiresAt);
        editor.apply();
    }
    
    public String getSubscriptionExpires() {
        return sharedPreferences.getString(KEY_SUBSCRIPTION_EXPIRES, "");
    }

    public void setSubscriptionActive(boolean isActive) {
        editor.putBoolean(KEY_SUBSCRIPTION_ACTIVE, isActive);
        editor.apply();
    }

    public boolean isSubscriptionActive() {
        return sharedPreferences.getBoolean(KEY_SUBSCRIPTION_ACTIVE, false);
    }
    
    // SMS Frequency
    public void setSmsFrequency(int hours) {
        editor.putInt(KEY_SMS_FREQUENCY, hours);
        editor.apply();
    }
    
    public int getSmsFrequency() {
        return sharedPreferences.getInt(KEY_SMS_FREQUENCY, 24); // Default 24 hours
    }
    
    // Default Template
    public void setDefaultTemplate(String template) {
        editor.putString(KEY_DEFAULT_TEMPLATE, template);
        editor.apply();
    }
    
    public String getDefaultTemplate() {
        return sharedPreferences.getString(KEY_DEFAULT_TEMPLATE, "");
    }
    
    public void setDefaultTemplateId(int templateId) {
        editor.putInt(KEY_DEFAULT_TEMPLATE_ID, templateId);
        editor.apply();
    }
    
    public int getDefaultTemplateId() {
        return sharedPreferences.getInt(KEY_DEFAULT_TEMPLATE_ID, -1);
    }
    
    // Clear all data (logout)
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
    
    // Clear only sensitive data but keep settings
    public void clearUserData() {
        editor.remove(KEY_IS_LOGGED_IN);
        editor.remove(KEY_USER_TOKEN);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_SUBSCRIPTION_EXPIRES);
        editor.remove(KEY_SUBSCRIPTION_ACTIVE);
        editor.apply();
    }
} 