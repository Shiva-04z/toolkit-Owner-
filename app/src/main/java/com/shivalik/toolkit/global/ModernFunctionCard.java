package com.shivalik.toolkit.global;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ModernFunctionCard {
    private LinearLayout functionCard;
    private ModernButtonWidget buttonWidget;
    private String title;

    private static final int CARD_BACKGROUND = 0xFFFFFFFF;
    private static final int CARD_ELEVATION = 0xFFE0E0E0;
    private static final int TEXT_PRIMARY = 0xFF212121;

    private void initializeFunctionCard(Context context, String title, View.OnClickListener onClickListener) {
        this.title = title;

        functionCard = new LinearLayout(context);
        functionCard.setOrientation(LinearLayout.VERTICAL);
        functionCard.setBackgroundColor(CARD_BACKGROUND);
        functionCard.setPadding(dpToPx(context, 20), dpToPx(context, 16), dpToPx(context, 20), dpToPx(context, 16));

        // Add elevation shadow effect
        functionCard.setElevation(dpToPx(context, 4));

        // Create title view
        createTitleView(context);

        // Create button section
        createButtonSection(context, onClickListener);

        // Add divider
        addDivider(context);
    }

    private void createTitleView(Context context) {
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(18);
        titleView.setTextColor(TEXT_PRIMARY);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setPadding(0, 0, 0, dpToPx(context, 12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleView.setLayoutParams(params);

        functionCard.addView(titleView);
    }

    private void createButtonSection(Context context, View.OnClickListener onClickListener) {
        LinearLayout buttonSection = new LinearLayout(context);
        buttonSection.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = dpToPx(context, 8);
        buttonSection.setLayoutParams(params);

        buttonWidget = new ModernButtonWidget();
        buttonSection.addView(buttonWidget.getButtonView(context, onClickListener));
        buttonSection.addView(buttonWidget.getStatusView(context));

        functionCard.addView(buttonSection);
    }

    private void addDivider(Context context) {
        View divider = new View(context);
        divider.setBackgroundColor(0xFFE0E0E0);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(context, 1)
        );
        params.topMargin = dpToPx(context, 16);
        divider.setLayoutParams(params);

        functionCard.addView(divider);
    }

    public boolean toggleCard() {
        return buttonWidget != null && buttonWidget.toggleButton();
    }

    public View getFunctionCard(Context context, String title, View.OnClickListener onClickListener) {
        if (functionCard == null || !this.title.equals(title)) {
            initializeFunctionCard(context, title, onClickListener);
        }
        return functionCard;
    }

    public boolean isCardActive() {
        return buttonWidget != null && buttonWidget.isActive();
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}