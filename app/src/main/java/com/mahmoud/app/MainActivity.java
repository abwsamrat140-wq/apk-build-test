package com.mahmoud.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MaterialButton toggleButton;
    private RecyclerView recyclerView;
    private TimeAdapter adapter;
    private boolean is24Hour = true;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            updateTime();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toggleButton = findViewById(R.id.toggle_button);
        recyclerView = findViewById(R.id.time_recycler);

        adapter = new TimeAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        toggleButton.setOnClickListener(v -> {
            is24Hour = !is24Hour;
            toggleButton.setText(is24Hour ? getString(R.string.use_12_hour) : getString(R.string.use_24_hour));
            updateTime();
        });

        // Set initial button text
        toggleButton.setText(is24Hour ? getString(R.string.use_12_hour) : getString(R.string.use_24_hour));
        handler.post(tickRunnable);
    }

    private void updateTime() {
        String pattern = is24Hour ? "HH:mm:ss" : "hh:mm:ss a";
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        String current = sdf.format(new Date());
        List<String> list = new ArrayList<>();
        list.add(current);
        adapter.submitList(list);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tickRunnable);
    }

    // ---------- Adapter ----------
    private static class TimeAdapter extends androidx.recyclerview.widget.ListAdapter<String, TimeAdapter.TimeViewHolder> {

        protected TimeAdapter() {
            super(DIFF_CALLBACK);
        }

        private static final androidx.recyclerview.widget.DiffUtil.ItemCallback<String> DIFF_CALLBACK =
                new androidx.recyclerview.widget.DiffUtil.ItemCallback<String>() {
                    @Override
                    public boolean areItemsTheSame(String oldItem, String newItem) {
                        return oldItem.equals(newItem);
                    }

                    @Override
                    public boolean areContentsTheSame(String oldItem, String newItem) {
                        return oldItem.equals(newItem);
                    }
                };

        @Override
        public TimeViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_time, parent, false);
            return new TimeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(TimeViewHolder holder, int position) {
            holder.bind(getItem(position));
        }

        static class TimeViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private final android.widget.TextView timeText;

            TimeViewHolder(android.view.View itemView) {
                super(itemView);
                timeText = itemView.findViewById(R.id.time_text);
            }

            void bind(String time) {
                timeText.setText(time);
            }
        }
    }
}
