package com.mahmoud.app;

import android.graphics.Color;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

/** Full-screen page that shows why the app stopped, on the phone, without logcat. */
public class CrashActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT = "report";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String report = getIntent().getStringExtra(EXTRA_REPORT);
        if (report == null) {
            report = "مفيش تفاصيل.";
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(40, 60, 40, 40);

        TextView title = new TextView(this);
        title.setText("التطبيق وقف. ده السبب:");
        title.setTextSize(22);
        title.setTextColor(Color.BLACK);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView body = new TextView(this);
        body.setText(report);
        body.setTextSize(13);
        body.setTextColor(Color.parseColor("#222222"));
        body.setMovementMethod(new ScrollingMovementMethod());
        body.setTextIsSelectable(true);
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button close = new Button(this);
        close.setText("تمام، اقفل");
        close.setGravity(Gravity.CENTER);
        close.setOnClickListener(v -> {
            try {
                File file = new File(getFilesDir(), MahmoudApp.CRASH_FILE);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Throwable ignored) {
            }
            finish();
        });
        root.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }
}
