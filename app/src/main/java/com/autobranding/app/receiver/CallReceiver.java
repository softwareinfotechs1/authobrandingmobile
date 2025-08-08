package com.autobranding.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.autobranding.app.service.CallMonitoringService;
import com.autobranding.app.utils.SharedPrefsManager;

public class CallReceiver extends BroadcastReceiver {

    private static final String TAG = "CallReceiver";
    private static String lastState = TelephonyManager.EXTRA_STATE_IDLE;

    private static String lastNumber = "";
    private static boolean isOutgoing = false;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        SharedPrefsManager prefsManager = new SharedPrefsManager(context);

        if (!prefsManager.isServiceEnabled()) {
            Log.d(TAG, "Service is disabled, not starting");
            return;
        }

        String action = intent.getAction();

        // Detect outgoing call number early
        if (Intent.ACTION_NEW_OUTGOING_CALL.equals(action)) {
            String number = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER);
            if (number != null && !number.isEmpty()) {
                lastNumber = number;
                isOutgoing = true;
                Log.d(TAG, "Outgoing call started: " + number);
            }
            return;
        }

        // Handle phone state changes
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(action)) return;

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        String incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);

        if (state == null) return;

        if (TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {
            lastNumber = incomingNumber;
            isOutgoing = false;
            lastState = "RINGING";
            Log.d(TAG, "RINGING: " + incomingNumber);
        } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(state)) {
                lastState = "OFFHOOK";
                // Sometimes incomingNumber is null for outgoing calls here
                if (incomingNumber != null && !incomingNumber.isEmpty()) {
                    lastNumber = incomingNumber;
                }
                Log.d(TAG, "OFFHOOK - Call ongoing with: " + lastNumber);
        } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(state)) {
                if ("OFFHOOK".equals(lastState) || "RINGING".equals(lastState)) {
                    Log.d(TAG, "CALL ENDED lastNumber=" + lastNumber);
                    if (lastNumber != null && !lastNumber.isEmpty()) {
                        // Tell CallMonitoringService to handle SMS
                        Intent svcIntent = new Intent(context, CallMonitoringService.class);
                        svcIntent.putExtra(CallMonitoringService.EXTRA_PHONE_NUMBER, lastNumber);
                        svcIntent.putExtra(CallMonitoringService.EXTRA_CALL_TYPE, isOutgoing ? "OUTGOING" : "INCOMING");
                        ContextCompat.startForegroundService(context.getApplicationContext(), svcIntent);
                    }
                }
                lastState = TelephonyManager.EXTRA_STATE_IDLE;
                lastNumber = "";
                isOutgoing = false;
        }
    }

}

