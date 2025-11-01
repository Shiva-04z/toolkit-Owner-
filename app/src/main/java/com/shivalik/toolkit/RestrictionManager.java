// RestrictionManager.java
package com.shivalik.toolkit;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.UserManager;
import android.util.Log;
import java.util.Map;

public class RestrictionManager {

    private static final String TAG = "RestrictionManager";
    private Context context;
    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;

    public RestrictionManager(Context context, DevicePolicyManager devicePolicyManager, ComponentName adminComponent) {
        this.context = context;
        this.devicePolicyManager = devicePolicyManager;
        this.adminComponent = adminComponent;
    }

    public void applyRestrictions(Map<String, Object> features) {
        try {
            if (features == null) {
                Log.e(TAG, "Features map is null");
                return;
            }

            Log.d(TAG, "Applying restrictions: " + features.toString());

            // Apply camera restriction
            if (features.containsKey("isCamera")) {
                boolean isCameraRestricted = getBooleanValue(features.get("isCamera"));
                devicePolicyManager.setCameraDisabled(adminComponent, isCameraRestricted);
                Log.d(TAG, "Camera restricted: " + isCameraRestricted);
            }

            // Apply app installation restriction
            if (features.containsKey("isAppInstallation")) {
                boolean isAppInstallationRestricted = getBooleanValue(features.get("isAppInstallation"));
                applyAppInstallationRestriction(isAppInstallationRestricted);
            }

            // Apply USB debugging restriction
            if (features.containsKey("isUSBDebug")) {
                boolean isUSBDebugRestricted = getBooleanValue(features.get("isUSBDebug"));
                applyUSBDebugRestriction(isUSBDebugRestricted);
            }

            // Apply developer options restriction
            if (features.containsKey("isDeveloperOptions")) {
                boolean isDevOptionsRestricted = getBooleanValue(features.get("isDeveloperOptions"));
                applyDeveloperOptionsRestriction(isDevOptionsRestricted);
            }

            // Apply settings restriction
            if (features.containsKey("isSetting")) {
                boolean isSettingsRestricted = getBooleanValue(features.get("isSetting"));
                applySettingsRestriction(isSettingsRestricted);
            }

            // Apply call restrictions
            if (features.containsKey("isIncomingCalls") || features.containsKey("isOutgoingCalls")) {
                boolean isIncomingRestricted = features.containsKey("isIncomingCalls") ?
                        getBooleanValue(features.get("isIncomingCalls")) : false;
                boolean isOutgoingRestricted = features.containsKey("isOutgoingCalls") ?
                        getBooleanValue(features.get("isOutgoingCalls")) : false;
                applyCallRestrictions(isIncomingRestricted, isOutgoingRestricted);
            }

            // Apply reset restrictions
            if (features.containsKey("isHardReset")) {
                boolean isHardResetRestricted = getBooleanValue(features.get("isHardReset"));
                applyResetRestrictions(isHardResetRestricted);
            }

            // Apply app blocking restriction
            if (features.containsKey("isAppBlocking")) {
                boolean isAppBlockingRestricted = getBooleanValue(features.get("isAppBlocking"));
                applyAppBlockingRestriction(isAppBlockingRestricted);
            }

            Log.d(TAG, "All restrictions applied successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error applying restrictions: " + e.getMessage(), e);
        }
    }

    private boolean getBooleanValue(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        } else if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return false;
    }

    private void applyAppInstallationRestriction(boolean restricted) {
        try {
            // Block uninstalling this app
            devicePolicyManager.setUninstallBlocked(adminComponent,
                    context.getPackageName(), restricted);

            // For Android 8.0+, you can use install packages restriction
            if (restricted) {
                devicePolicyManager.addUserRestriction(adminComponent,
                        UserManager.DISALLOW_INSTALL_APPS);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent,
                        UserManager.DISALLOW_INSTALL_APPS);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying app installation restriction: " + e.getMessage());
        }
    }

    private void applyUSBDebugRestriction(boolean restricted) {
        try {
            // For USB debugging, we need to use secure settings
            // Note: This requires the app to be device owner
            if (devicePolicyManager.isDeviceOwnerApp(context.getPackageName())) {
                devicePolicyManager.setSecureSetting(adminComponent,
                        "adb_enabled", restricted ? "0" : "1");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying USB debug restriction: " + e.getMessage());
        }
    }

    private void applyDeveloperOptionsRestriction(boolean restricted) {
        try {
            // Restrict access to developer options through secure settings
            if (devicePolicyManager.isDeviceOwnerApp(context.getPackageName())) {
                devicePolicyManager.setSecureSetting(adminComponent,
                        "development_settings_enabled", restricted ? "0" : "1");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying developer options restriction: " + e.getMessage());
        }
    }

    private void applySettingsRestriction(boolean restricted) {
        try {
            // This is a more complex restriction - we can block access to settings app
            // by adding it to the blocked applications list
            if (restricted) {
                // Common settings package names
                String[] settingsPackages = {
                        "com.android.settings",
                        "com.google.android.settings",
                        "com.sec.android.settings"
                };

                for (String pkg : settingsPackages) {
                    try {
                        devicePolicyManager.addPersistentPreferredActivity(adminComponent,
                                getSettingsIntentFilter(), getComponentName(pkg));
                    } catch (Exception e) {
                        Log.d(TAG, "Could not block settings package: " + pkg);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying settings restriction: " + e.getMessage());
        }
    }

    private void applyCallRestrictions(boolean incomingRestricted, boolean outgoingRestricted) {
        try {


            // Note: There's no direct outgoing calls restriction in UserManager
            // You can implement this by monitoring calls or using telecom manager
            if (outgoingRestricted) {
                Log.d(TAG, "Outgoing call restriction requested - requires custom implementation");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying call restrictions: " + e.getMessage());
        }
    }

    private void applyResetRestrictions(boolean hardResetRestricted) {
        try {
            // Factory reset protection through user restrictions
            if (hardResetRestricted) {
                devicePolicyManager.addUserRestriction(adminComponent,
                        UserManager.DISALLOW_FACTORY_RESET);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent,
                        UserManager.DISALLOW_FACTORY_RESET);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying reset restrictions: " + e.getMessage());
        }
    }

    private void applyAppBlockingRestriction(boolean restricted) {
        try {
            if (restricted) {
                // Add common apps to block list
                String[] appsToBlock = {
                        "com.android.browser",
                        "com.android.chrome",
                        "com.sec.android.app.sbrowser"
                };

                for (String app : appsToBlock) {
                    try {
                        devicePolicyManager.setApplicationHidden(adminComponent, app, true);
                    } catch (Exception e) {
                        Log.d(TAG, "Could not hide app: " + app);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying app blocking restriction: " + e.getMessage());
        }
    }

    // Helper method to create intent filter for settings
    private android.content.IntentFilter getSettingsIntentFilter() {
        android.content.IntentFilter filter = new android.content.IntentFilter();
        filter.addAction(android.content.Intent.ACTION_MAIN);
        filter.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        filter.addCategory(android.content.Intent.CATEGORY_APP_CONTACTS);
        filter.addCategory(android.content.Intent.CATEGORY_APP_MAPS);
        return filter;
    }

    // Helper method to create component name
    private android.content.ComponentName getComponentName(String packageName) {
        return new android.content.ComponentName(packageName, packageName + ".SettingsActivity");
    }
}