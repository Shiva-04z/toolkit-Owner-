package com.shivalik.toolkit.features.homepage;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.shivalik.toolkit.MyDeviceAdminReceiver;
import com.shivalik.toolkit.global.ModernFunctionCard;

import static android.os.UserManager.*;

public class HomePageView {

    private ScrollView scrollContainer;
    private LinearLayout homePageLayout;
    private ComponentName adminComponent;
    private DevicePolicyManager devicePolicyManager;

    private static final int LAYOUT_PADDING_DP = 16;
    private static final int CARD_MARGIN_DP = 8;
    private static final int STATUS_CARD_MARGIN_DP = 16;

    private void initializeLayout(Context context, Activity activity) {
        adminComponent = new ComponentName(context, MyDeviceAdminReceiver.class);
        devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);

        // Create ScrollView as main container
        scrollContainer = new ScrollView(context);
        scrollContainer.setFillViewport(true);

        // Create LinearLayout for vertical scrolling
        homePageLayout = new LinearLayout(context);
        homePageLayout.setOrientation(LinearLayout.VERTICAL);
        homePageLayout.setPadding(dpToPx(context, LAYOUT_PADDING_DP),
                dpToPx(context, LAYOUT_PADDING_DP),
                dpToPx(context, LAYOUT_PADDING_DP),
                dpToPx(context, LAYOUT_PADDING_DP));
        homePageLayout.setBackgroundColor(0xFFFAFAFA);

        // Add LinearLayout to ScrollView
        scrollContainer.addView(homePageLayout);

        addStatusIndicators(context);
        addHeaderView(context);
        initializeFeatureCards(context);
    }

    private void addStatusIndicators(Context context) {
        // Create status container
        LinearLayout statusContainer = new LinearLayout(context);
        statusContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        containerParams.setMargins(0, 0, 0, dpToPx(context, STATUS_CARD_MARGIN_DP));
        statusContainer.setLayoutParams(containerParams);

        // Device Admin Status
        boolean isDeviceAdminActive = devicePolicyManager.isAdminActive(adminComponent);
        statusContainer.addView(createStatusCard(context,
                "Device Admin",
                isDeviceAdminActive,
                "Required for basic device management features",
                isDeviceAdminActive ? 0xFF4CAF50 : 0xFFF44336));

        // Device Owner Status
        boolean isDeviceOwner = devicePolicyManager.isDeviceOwnerApp(context.getPackageName());
        statusContainer.addView(createStatusCard(context,
                "Device Owner",
                isDeviceOwner,
                "Required for advanced restrictions and policies",
                isDeviceOwner ? 0xFF4CAF50 : 0xFFFF9800));

        homePageLayout.addView(statusContainer);
    }

    private View createStatusCard(Context context, String title, boolean isActive,
                                  String description, int color) {
        LinearLayout statusCard = new LinearLayout(context);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setBackgroundColor(0xFFFFFFFF);
        statusCard.setPadding(dpToPx(context, 16), dpToPx(context, 12),
                dpToPx(context, 16), dpToPx(context, 12));
        statusCard.setElevation(dpToPx(context, 2));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dpToPx(context, 8));
        statusCard.setLayoutParams(cardParams);

        // Title row
        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Status indicator
        View statusIndicator = new View(context);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                dpToPx(context, 8),
                dpToPx(context, 8)
        );
        indicatorParams.setMargins(0, dpToPx(context, 8), dpToPx(context, 12), 0);
        statusIndicator.setLayoutParams(indicatorParams);
        statusIndicator.setBackgroundColor(color);
        statusIndicator.setElevation(dpToPx(context, 1));
        titleRow.addView(statusIndicator);

        // Title text
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTextColor(0xFF212121);
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);
        titleRow.addView(titleView);

        statusCard.addView(titleRow);

        // Status text
        TextView statusView = new TextView(context);
        statusView.setText(isActive ? "ACTIVE" : "INACTIVE");
        statusView.setTextSize(14);
        statusView.setTextColor(isActive ? 0xFF4CAF50 : 0xFFF44336);
        statusView.setTypeface(statusView.getTypeface(), android.graphics.Typeface.BOLD);
        statusView.setPadding(dpToPx(context, 20), dpToPx(context, 4), 0, dpToPx(context, 4));
        statusCard.addView(statusView);

        // Description text
        TextView descView = new TextView(context);
        descView.setText(description);
        descView.setTextSize(12);
        descView.setTextColor(0xFF757575);
        descView.setPadding(dpToPx(context, 20), 0, 0, 0);
        statusCard.addView(descView);

        return statusCard;
    }

    private void addHeaderView(Context context) {
        TextView header = new TextView(context);
        header.setText("Device Management");
        header.setTextSize(24);
        header.setTextColor(0xFF212121);
        header.setPadding(0, dpToPx(context, 8), 0, dpToPx(context, 16));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dpToPx(context, 8), 0, dpToPx(context, 16));
        header.setLayoutParams(params);

        homePageLayout.addView(header);
    }

    private void initializeFeatureCards(Context context) {
        // Security Features
        createCard(context, "Camera Control",
                v -> toggleCameraRestriction((ModernFunctionCard) v.getTag()));

        createCard(context, "Device Lock",
                v -> triggerDeviceLock((ModernFunctionCard) v.getTag()));

        createCard(context, "Developer Options",
                v -> toggleDeveloperOptions((ModernFunctionCard) v.getTag()));

        createCard(context, "USB Debugging",
                v -> toggleUSBDebugging((ModernFunctionCard) v.getTag()));

        // Communication Features
        createCard(context, "Outgoing Calls",
                v -> toggleOutgoingCalls((ModernFunctionCard) v.getTag()));

        createCard(context, "App Installation",
                v -> toggleAppInstallation((ModernFunctionCard) v.getTag()));

        // System Features
        createCard(context, "Factory Reset",
                v -> toggleFactoryReset((ModernFunctionCard) v.getTag()));

        createCard(context, "Safe Boot",
                v -> toggleSafeBoot((ModernFunctionCard) v.getTag()));
    }

    private void createCard(Context context, String title, View.OnClickListener clickListener) {
        ModernFunctionCard card = new ModernFunctionCard();
        View cardView = card.getFunctionCard(context, title, v -> {
            clickListener.onClick(v);
            v.setTag(card);
        });
        cardView.setTag(card);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(context, CARD_MARGIN_DP));
        cardView.setLayoutParams(params);

        homePageLayout.addView(cardView);
    }

    // Feature toggle methods with proper error handling
    private void toggleCameraRestriction(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            devicePolicyManager.setCameraDisabled(adminComponent, newState);
        } catch (SecurityException e) {
            handleSecurityException(card, "Camera control");
        }
    }

    private void triggerDeviceLock(ModernFunctionCard card) {
        try {
            devicePolicyManager.lockNow();
            // Lock is an immediate action, not a state - reset the button
            card.toggleCard(); // Reset to original state
        } catch (SecurityException e) {
            handleSecurityException(card, "Device lock");
        }
    }

    private void toggleDeveloperOptions(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_DEBUGGING_FEATURES);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_DEBUGGING_FEATURES);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "Developer options");
        }
    }

    private void toggleUSBDebugging(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_USB_FILE_TRANSFER);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_USB_FILE_TRANSFER);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "USB debugging");
        }
    }

    private void toggleOutgoingCalls(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_OUTGOING_CALLS);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_OUTGOING_CALLS);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "Outgoing calls");
        }
    }

    private void toggleAppInstallation(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_INSTALL_APPS);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_INSTALL_APPS);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "App installation");
        }
    }

    private void toggleFactoryReset(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_FACTORY_RESET);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_FACTORY_RESET);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "Factory reset");
        }
    }

    private void toggleSafeBoot(ModernFunctionCard card) {
        try {
            boolean newState = card.toggleCard();
            if (newState) {
                devicePolicyManager.addUserRestriction(adminComponent, DISALLOW_SAFE_BOOT);
            } else {
                devicePolicyManager.clearUserRestriction(adminComponent, DISALLOW_SAFE_BOOT);
            }
        } catch (SecurityException e) {
            handleSecurityException(card, "Safe boot");
        }
    }

    private void handleSecurityException(ModernFunctionCard card, String feature) {
        // Revert the toggle if operation failed
        if (card.isCardActive()) {
            card.toggleCard();
        }
        System.err.println("Security exception for: " + feature);
    }

    public View showHomePageView(Context context, Activity activity) {
        initializeLayout(context, activity);
        return scrollContainer;
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}