package com.test.mini;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Root layout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F5F5F5"));
        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        
        // Title
        TextView title = new TextView(this);
        title.setText("التطبيق الإسلامي");
        title.setTextSize(24);
        title.setTextColor(Color.parseColor("#2E7D32"));
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, dpToPx(24), 0, dpToPx(24));
        title.setLayoutParams(titleParams);
        root.addView(title);
        
        // Sample content
        TextView content = new TextView(this);
        content.setText("بِسْمِ اللهِ الرَّحْمَنِ الرَّحِيمِ\n\n" +
                "«إِنَّ اللَّهَ وَمَلائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ»\n" +
                "— سورة الأحزاب: 56");
        content.setTextSize(16);
        content.setTextColor(Color.DKGRAY);
        content.setGravity(Gravity.CENTER);
        root.addView(content);
        
        setContentView(root);
    }

    // Helper method to convert dp to pixels
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
