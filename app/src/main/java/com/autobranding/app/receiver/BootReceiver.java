package com.autobranding.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.autobranding.app.service.CallMonitoringService;
import com.autobranding.app.utils.SharedPrefsManager;

public class BootReceiver extends BroadcastReceiver {
    
    private static final String TAG = "BootReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "Boot completed, checking if service should be started");
            
            SharedPrefsManager prefsManager = new SharedPrefsManager(context);
            
            // Start service if user is logged in and subscription is active
            if (prefsManager.isLoggedIn() && prefsManager.isSubscriptionActive()) {
                Log.d(TAG, "Starting call monitoring service on boot");
                Intent serviceIntent = new Intent(context, CallMonitoringService.class);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
            } else {
                Log.d(TAG, "Service not started: user not logged in or subscription not active");
            }
        }
    }
} 