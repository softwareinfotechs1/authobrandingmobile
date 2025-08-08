package com.autobranding.app;

import android.app.Application;
import android.content.Context;

import com.autobranding.app.data.AppDatabase;
import com.autobranding.app.data.repository.SmsRepository;
import com.autobranding.app.network.ApiService;
import com.autobranding.app.network.RetrofitClient;

public class AutoBrandingApplication extends Application {
    
    private static AutoBrandingApplication instance;
    private AppDatabase database;
    private ApiService apiService;
    private SmsRepository smsRepository;
    
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize database
        database = AppDatabase.getInstance(this);
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        // Initialize repositories
        smsRepository = new SmsRepository(database.smsDao());
    }
    
    public static AutoBrandingApplication getInstance() {
        return instance;
    }
    
    public AppDatabase getDatabase() {
        return database;
    }
    
    public ApiService getApiService() {
        return apiService;
    }
    
    public SmsRepository getSmsRepository() {
        return smsRepository;
    }
    
    public static Context getAppContext() {
        return instance.getApplicationContext();
    }
} 