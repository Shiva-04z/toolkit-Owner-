// DeviceAdminReceiver.java
package com.shivalik.toolkit;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import static android.app.admin.DevicePolicyManager.EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE;

public class MyDeviceAdminReceiver extends DeviceAdminReceiver {

    private static final String TAG = "DeviceAdminReceiver";

    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Log.d(TAG, "Device admin enabled");

        // Extract userId from intent extras if available
        extractUserIdFromIntent(context, intent);
    }

    @Override
    public void onProfileProvisioningComplete(Context context, Intent intent) {
        super.onProfileProvisioningComplete(context, intent);
        Log.d(TAG, "Profile provisioning complete");

        // Extract userId from intent extras
        extractUserIdFromIntent(context, intent);
    }

    private void extractUserIdFromIntent(Context context, Intent intent) {
        try {
            if (intent != null && intent.hasExtra(EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE)) {
                Bundle adminExtras = intent.getBundleExtra(EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE);
                if (adminExtras != null && adminExtras.containsKey("userId")) {
                    String userId = adminExtras.getString("userId");
                    Log.d(TAG, "Extracted userId from intent: " + userId);

                    // Save to SharedPreferences for persistence
                    context.getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putString("user_id", userId)
                            .apply();

                    // Restart the application to initialize with userId
                    Intent restartIntent = context.getPackageManager()
                            .getLaunchIntentForPackage(context.getPackageName());
                    if (restartIntent != null) {
                        restartIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        context.startActivity(restartIntent);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error extracting userId from intent: " + e.getMessage());
        }
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        super.onDisabled(context, intent);
        Log.d(TAG, "Device admin disabled");
    }
}