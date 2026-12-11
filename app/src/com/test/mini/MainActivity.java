package com.test.mini;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "counter_prefs";
    private static final String KEY_COUNT = "count";

    private TextView counterTextView;
    private int count;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        count = prefs.getInt(KEY_COUNT, 0);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setGravity(Gravity.CENTER);
        rootLayout.setBackgroundColor(Color.parseColor("#101418"));
        rootLayout.setPadding(32, 32, 32, 32);

        counterTextView = new TextView(this);
        counterTextView.setTextSize(48);
        counterTextView.setTextColor(Color.WHITE);
        counterTextView.setGravity(Gravity.CENTER);
        counterTextView.setText(getCounterLabel());

        LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tvParams.bottomMargin = 64;
        rootLayout.addView(counterTextView, tvParams);

        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.CENTER);

        Button incrementButton = new Button(this);
        incrementButton.setText("+1");
        incrementButton.setTextColor(Color.WHITE);
        incrementButton.setBackgroundColor(Color.parseColor("#2A2F35"));
        incrementButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                count++;
                updateUI();
            }
        });

        Button resetButton = new Button(this);
        resetButton.setText("Reset");
        resetButton.setTextColor(Color.WHITE);
        resetButton.setBackgroundColor(Color.parseColor("#2A2F35"));
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                count = 0;
                updateUI();
            }
        });

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.leftMargin = 16;
        btnParams.rightMargin = 16;

        buttonLayout.addView(incrementButton, btnParams);
        buttonLayout.addView(resetButton, btnParams);

        rootLayout.addView(buttonLayout);

        setContentView(rootLayout);
    }

    private String getCounterLabel() {
        return "العدد: " + count;
    }

    private void updateUI() {
        counterTextView.setText(getCounterLabel());
        saveCount();
    }

    private void saveCount() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_COUNT, count);
        editor.apply();
    }
}
