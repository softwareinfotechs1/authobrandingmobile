package com.autobranding.app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.R;
import com.autobranding.app.data.entity.SmsLog;
import com.autobranding.app.data.repository.SmsRepository;
import com.autobranding.app.receiver.CallReceiver;
import com.autobranding.app.utils.SharedPrefsManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CallMonitoringService extends Service {

    private static final String TAG = "CallMonitoringService";
    private static final String CHANNEL_ID = "CallMonitoringChannel";
    private static final int NOTIFICATION_ID = 1001;

    public static final String EXTRA_PHONE_NUMBER = "extra_phone_number";
    public static final String EXTRA_CALL_TYPE = "extra_call_type";

    private SmsRepository smsRepository;
    private SharedPrefsManager prefsManager;
    private ExecutorService ioExecutor;

    private CallReceiver callReceiver;

    @Override
    public void onCreate() {
        super.onCreate();
        // Use application context for singletons / prefs
        smsRepository = new SmsRepository(AutoBrandingApplication.getInstance().getDatabase().smsDao());
        prefsManager = new SharedPrefsManager(getApplicationContext());
        ioExecutor = Executors.newSingleThreadExecutor();

        createNotificationChannel();
        registerCallReceiver();
        Log.d(TAG, "Call Monitoring started");
    }

    @Override
    public int onStartCommand(final Intent intent, int flags, int startId) {
        createNotificationChannel();

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Call Monitor Service")
                .setContentText("Service is running")
                .setSmallIcon(R.drawable.ic_phone) // your icon
                .setOngoing(true) // so user knows it's running
                .build();

        // 1) Must call startForeground quickly when started via startForegroundService()
//        TRAGET SDK 34
//        startForeground(NOTIFICATION_ID, notification);

        //WORK FOR 35
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Q = API 29
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        // 2) Quick subscription check on background thread (but keep decision fast)
        if (!prefsManager.isSubscriptionActive()) {
            Log.d(TAG, "Subscription not active – stopping service");
            stopSelf();
            return START_NOT_STICKY;
        }

        // If the service was invoked with a phone number (from CallReceiver), handle it:
        if (intent != null && intent.hasExtra(EXTRA_PHONE_NUMBER)) {
            final String phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER);
            final String callType = intent.getStringExtra(EXTRA_CALL_TYPE); // optional

            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                // Do heavy work off main thread
                ioExecutor.execute(() -> handleCallEvent(phoneNumber, callType == null ? "UNKNOWN" : callType));
            }
        }else {
            registerCallReceiver();
        }


        // Keep service running (sticky) if you want continuous monitoring (you can change per requirements)
        return START_STICKY;
    }

    private void registerCallReceiver() {
        if (callReceiver == null) {
            callReceiver = new CallReceiver();
            IntentFilter filter = new IntentFilter();
            filter.addAction("android.intent.action.PHONE_STATE");
            filter.addAction("android.intent.action.NEW_OUTGOING_CALL");
            filter.setPriority(IntentFilter.SYSTEM_HIGH_PRIORITY); // ensures early capture
            registerReceiver(callReceiver, filter);
            Log.d(TAG, "CallReceiver registered");
        }
    }


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // Not a bound service
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        // Stop executor if running
        if (ioExecutor != null && !ioExecutor.isShutdown()) {
            ioExecutor.shutdownNow();
        }

        // Unregister call receiver if present
        if (callReceiver != null) {
            unregisterReceiver(callReceiver);
            callReceiver = null;
            Log.d(TAG, "CallReceiver unregistered");
        }

        prefsManager.setServiceEnabled(false);

        // Show "Service stopped" notification
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Call Monitor Service")
                .setContentText("Service stopped")
                .setSmallIcon(R.drawable.ic_phone)
                .setAutoCancel(true) // disappears if user taps it
                .build();

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(1, notification);
        }

        Log.d(TAG, "CallMonitoringService destroyed");
    }


    // ------------- Core logic (runs from background thread) -------------
    private void handleCallEvent(String phoneNumber, String callType) {
        Log.d(TAG, "handleCallEvent (bg): " + callType + " -> " + phoneNumber);

        // Ensure prefs are available (already initialized in onCreate)
        if (prefsManager == null) {
            prefsManager = new SharedPrefsManager(getApplicationContext());
        }

        // Check login & subscription
        if (!prefsManager.isLoggedIn()) {
            Log.w(TAG, "User not logged in, skipping SMS");
            return;
        }
        if (!prefsManager.isSubscriptionActive()) {
            Log.w(TAG, "Subscription inactive, skipping SMS");
            return;
        }

        // Frequency check (DB query must run on background thread — we are on a background thread)
        if (!shouldSendSms(phoneNumber)) {
            Log.d(TAG, "Frequency window not elapsed, skipping SMS for " + phoneNumber);
            return;
        }

        // Template (use pref or fallback)
        String template = prefsManager.getDefaultTemplate();
        if (template == null || template.isEmpty()) {
            template = "Thanks for calling. We will contact you shortly."; // fallback
        }
        Log.d(TAG, "SMS TEMPLATE IS" + template);
        // Send via SIM and then log
        boolean sent = sendSmsViaSim(phoneNumber, template);
        SmsLog smsLog = new SmsLog(phoneNumber, callType, System.currentTimeMillis(), template, sent, template);

        // Insert log (DB) on same background thread
        try {
            smsRepository.insert(smsLog);
        } catch (Exception e) {
            Log.e(TAG, "DB insert failed: " + e.getMessage(), e);
        }
    }

    private boolean shouldSendSms(String phoneNumber) {
        try {
            int frequencyHours = prefsManager.getSmsFrequency();
            Log.d(TAG, "Frequency is " + frequencyHours + "Hrs");
            long cutoffTime = System.currentTimeMillis() - (frequencyHours * 60L * 60L * 1000L);
            int smsCount = smsRepository.getSmsCountForNumberSince(phoneNumber, cutoffTime);
            return smsCount == 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking sms frequency", e);
            // In case of DB errors, be conservative and skip sending
            return false;
        }
    }

    private boolean sendSmsViaSim(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Log.d(TAG, "SMS sent via SIM to " + phoneNumber);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "sendSmsViaSim failed: " + e.getMessage(), e);
            return false;
        }
    }

    // ------------- Notification utilities -------------
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Call Monitoring",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Call monitoring is running");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private Notification createNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Auto Branding")
                .setContentText("Call monitoring service is running")
                .setSmallIcon(R.drawable.ic_notification) // ensure this exists
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true);
        return builder.build();
    }
}
