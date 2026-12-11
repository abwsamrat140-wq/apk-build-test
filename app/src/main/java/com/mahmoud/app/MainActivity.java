package com.mahmoud.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private NoteAdapter adapter;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "app.db").build();
        adapter = new NoteAdapter();

        RecyclerView rv = findViewById(R.id.list);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        final TextInputEditText input = findViewById(R.id.input);
        MaterialButton add = findViewById(R.id.add);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String t = input.getText() == null ? "" : input.getText().toString().trim();
                if (t.isEmpty()) return;
                final Note n = new Note(t);
                new Thread(new Runnable() {
                    @Override public void run() {
                        db.noteDao().insert(n);
                        final List<Note> all = db.noteDao().all();
                        main.post(new Runnable() {
                            @Override public void run() {
                                adapter.setItems(all);
                                input.setText("");
                            }
                        });
                    }
                }).start();
            }
        });

        MaterialButton net = findViewById(R.id.net);
        net.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new Thread(new Runnable() {
                    @Override public void run() {
                        String msg;
                        try {
                            OkHttpClient c = new OkHttpClient();
                            Request r = new Request.Builder().url("https://api.github.com/").build();
                            Response resp = c.newCall(r).execute();
                            msg = "HTTP " + resp.code();
                            resp.close();
                        } catch (IOException e) {
                            msg = "net error";
                        }
                        final String m = msg;
                        main.post(new Runnable() {
                            @Override public void run() {
                                Toast.makeText(MainActivity.this, m, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }).start();
            }
        });

        new Thread(new Runnable() {
            @Override public void run() {
                final List<Note> all = db.noteDao().all();
                main.post(new Runnable() {
                    @Override public void run() { adapter.setItems(all); }
                });
            }
        }).start();
    }
}
