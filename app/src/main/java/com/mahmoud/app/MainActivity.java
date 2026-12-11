package com.mahmoud.app;

import android.os.Bundle;
import android.view.ViewGroup;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SimpleAdapter adapter;
    private List<String> items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        recyclerView = findViewById(R.id.recyclerView);
        items = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            items.add(getString(R.string.button_label) + " " + i);
        }
        adapter = new SimpleAdapter(items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private static class SimpleAdapter extends RecyclerView.Adapter<SimpleAdapter.ViewHolder> {

        private final List<String> data;

        SimpleAdapter(List<String> data) {
            this.data = data;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            CardView cardView = new CardView(parent.getContext());
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(16, 16, 16, 0);
            cardView.setLayoutParams(lp);
            cardView.setRadius(12f);
            cardView.setCardElevation(8f);
            cardView.setUseCompatPadding(true);

            Button button = new Button(parent.getContext());
            button.setLayoutParams(new CardView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            button.setAllCaps(false);
            cardView.addView(button);
            return new ViewHolder(cardView, button);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            String text = data.get(position);
            holder.button.setText(text);
            holder.button.setOnClickListener(v ->
                Toast.makeText(v.getContext(), text + " clicked", Toast.LENGTH_SHORT).show()
            );
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            Button button;
            ViewHolder(View itemView, Button button) {
                super(itemView);
                this.button = button;
            }
        }
    }
}
