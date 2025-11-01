package com.shivalik.toolkit.global;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

public class ModernButtonWidget {
    private boolean isActive = false;
    private Button button;
    private TextView statusView;

    private static final int COLOR_ACTIVE = 0xFF4CAF50;  // Green
    private static final int COLOR_INACTIVE = 0xFFF44336; // Red
    private static final int COLOR_PRIMARY = 0xFF2196F3;  // Blue

    private void initializeButton(Context context, View.OnClickListener onClickListener) {
        button = new Button(context);
        button.setText(isActive ? "Deactivate" : "Activate");
        button.setBackgroundColor(COLOR_PRIMARY);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setPadding(dpToPx(context, 16), dpToPx(context, 8), dpToPx(context, 16), dpToPx(context, 8));
        button.setElevation(dpToPx(context, 2));
        button.setOnClickListener(onClickListener);
    }

    private void initializeStatusView(Context context) {
        statusView = new TextView(context);
        updateStatusView();
        statusView.setTextSize(14);
        statusView.setTypeface(Typeface.DEFAULT_BOLD);
        statusView.setPadding(dpToPx(context, 16), 0, 0, 0);
    }

    private void updateStatusView() {
        if (statusView != null) {
            statusView.setText(isActive ? "ACTIVE" : "INACTIVE");
            statusView.setTextColor(isActive ? COLOR_ACTIVE : COLOR_INACTIVE);
        }
    }

    public boolean toggleButton() {
        isActive = !isActive;
        if (button != null) {
            button.setText(isActive ? "Deactivate" : "Activate");
        }
        updateStatusView();
        return isActive;
    }

    public View getStatusView(Context context) {
        if (statusView == null) {
            initializeStatusView(context);
        }
        return statusView;
    }

    public View getButtonView(Context context, View.OnClickListener onClickListener) {
        if (button == null) {
            initializeButton(context, onClickListener);
        }
        return button;
    }

    public boolean isActive() {
        return isActive;
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}