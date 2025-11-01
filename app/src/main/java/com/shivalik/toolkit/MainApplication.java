// MainApplication.java
package com.shivalik.toolkit;

import android.app.Application;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class MainApplication extends Application {

    private static final String TAG = "MainApplication";
    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;
    private RestrictionManager restrictionManager;
    private String userId;

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize Device Policy Manager
        devicePolicyManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, MyDeviceAdminReceiver.class);
        restrictionManager = new RestrictionManager(this, devicePolicyManager, adminComponent);

        // Extract userId from provisioning extras
        extractUserIdFromProvisioningExtras();

        // Start periodic Firebase sync if we have userId
        if (userId != null && !userId.isEmpty()) {
            startFirebaseSyncWorker();
            saveUserIdToPrefs(userId);
        } else {
            Log.e(TAG, "User ID not available, cannot start Firebase sync");
        }
    }

    private void extractUserIdFromProvisioningExtras() {
        try {
                userId = getUserIdFromPrefs();
        } catch (Exception e) {
            Log.e(TAG, "Error extracting userId from provisioning extras: " + e.getMessage());
            userId = getUserIdFromPrefs();
        }
    }

    private String getUserIdFromPrefs() {
        return getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
                .getString("user_id", null);
    }

    private void saveUserIdToPrefs(String userId) {
        getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
                .edit()
                .putString("user_id", userId)
                .apply();
    }

    private void startFirebaseSyncWorker() {
        PeriodicWorkRequest syncWorkRequest = new PeriodicWorkRequest.Builder(
                FirebaseSyncWorker.class,
                10, // Every 10 seconds
                TimeUnit.SECONDS
        ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "firebase_sync_work",
                ExistingPeriodicWorkPolicy.KEEP,
                syncWorkRequest
        );

        Log.d(TAG, "Started Firebase sync worker for userId: " + userId);
    }

    public RestrictionManager getRestrictionManager() {
        return restrictionManager;
    }

    public String getUserId() {
        return userId;
    }
}