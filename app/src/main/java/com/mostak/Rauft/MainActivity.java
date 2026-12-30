package com.mostak.Rauft;

import android.app.Activity;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private int dp(float value) { return (int) (value * getResources().getDisplayMetrics().density + .5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7, 25, 22));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(42), dp(28), dp(28));
        root.setBackgroundColor(Color.rgb(7, 25, 22));

        TextView logo = new TextView(this);
        logo.setText("R");
        logo.setTextColor(Color.WHITE);
        logo.setTextSize(64);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setBackgroundResource(com.mostak.Rauft.R.drawable.rauft_logo);
        root.addView(logo, new LinearLayout.LayoutParams(dp(132), dp(132)));

        TextView title = new TextView(this);
        title.setText("Rauft Keyboard");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(22);
        root.addView(title, titleParams);

        TextView subtitle = new TextView(this);
        subtitle.setText("Fast, private and made for your style\nEnglish • বাংলা • Banglish • Voice");
        subtitle.setTextColor(Color.rgb(166, 190, 184));
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        Button enable = new Button(this);
        enable.setText("ENABLE RAUFT");
        enable.setTextColor(Color.rgb(0, 46, 42));
        enable.setTextSize(14);
        enable.setAllCaps(false);
        enable.setBackgroundColor(Color.rgb(24, 215, 160));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(54));
        buttonParams.topMargin = dp(42);
        root.addView(enable, buttonParams);
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));

        Button microphone = new Button(this);
        microphone.setText("ALLOW MICROPHONE FOR VOICE TYPING");
        microphone.setTextColor(Color.rgb(24, 215, 160));
        microphone.setAllCaps(false);
        microphone.setBackgroundColor(Color.TRANSPARENT);
        root.addView(microphone, new LinearLayout.LayoutParams(-1, dp(54)));
        microphone.setOnClickListener(v -> {
            if (android.os.Build.VERSION.SDK_INT >= 23 &&
                    checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 40);
            }
        });

        Button choose = new Button(this);
        choose.setText("SWITCH TO RAUFT");
        choose.setTextColor(Color.rgb(24, 215, 160));
        choose.setAllCaps(false);
        choose.setBackgroundColor(Color.TRANSPARENT);
        root.addView(choose, new LinearLayout.LayoutParams(-1, dp(54)));
        choose.setOnClickListener(v -> {
            android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        setContentView(root);
    }
}
