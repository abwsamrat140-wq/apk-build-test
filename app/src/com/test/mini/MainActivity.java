package com.test.mini;
import android.app.Activity;

import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView clockTextView;
    private Button toggleButton;
    private final Handler handler = new Handler();
    private boolean is24Hour = true; // start with 24‑hour format
    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUiProgrammatically();
        handler.post(tickRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tickRunnable);
    }

    private void buildUiProgrammatically() {
        // Root layout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);

        // Clock TextView
        clockTextView = new TextView(this);
        clockTextView.setTextSize(48);
        clockTextView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams clockParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clockParams.setMargins(0, 0, 0, 48);
        root.addView(clockTextView, clockParams);

        // Toggle Button
        toggleButton = new Button(this);
        toggleButton.setText(getToggleButtonLabel());
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                is24Hour = !is24Hour;
                toggleButton.setText(getToggleButtonLabel());
                updateClock(); // refresh immediately
            }
        });
        root.addView(toggleButton,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private String getToggleButtonLabel() {
        return is24Hour ? "Switch to 12‑hour" : "Switch to 24‑hour";
    }

    private void updateClock() {
        String pattern = is24Hour ? "HH:mm:ss" : "hh:mm:ss a";
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        String time = sdf.format(new Date());
        clockTextView.setText(time);
    }
}
