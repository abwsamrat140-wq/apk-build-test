package com.mahmoud.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.room.*;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.content.Intent;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.os.AsyncTask;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.List;
import java.util.ArrayList;
import okhttp3.*;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoteAdapter noteAdapter;
    private Button btnCamera, btnFetch;
    private ActivityResultLauncher<Intent> cameraLauncher;

    private NoteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        recyclerView = findViewById(R.id.recyclerView);
        btnCamera = findViewById(R.id.btnCamera);
        btnFetch = findViewById(R.id.btnFetch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new NoteAdapter(new ArrayList<>());
        recyclerView.setAdapter(noteAdapter);

        db = Room.databaseBuilder(getApplicationContext(),
                NoteDatabase.class, "notes-db").allowMainThreadQueries().build();

        loadNotes();

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Bundle extras = result.getData().getExtras();
                        Bitmap image = (Bitmap) extras.get("data");
                        // حفظ الصورة في ملاحظة (مبسط)
                        Note note = new Note();
                        note.title = getString(R.string.camera);
                        note.content = "تم التقاط صورة";
                        db.noteDao().insert(note);
                        loadNotes();
                    }
                });

        btnCamera.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(intent);
        });

        btnFetch.setOnClickListener(v -> fetchDataFromInternet());
    }

    private void loadNotes() {
        List<Note> notes = db.noteDao().getAll();
        noteAdapter.setNotes(notes);
    }

    private void fetchDataFromInternet() {
        new AsyncTask<Void, Void, List<String>>() {
            @Override
            protected List<String> doInBackground(Void... voids) {
                List<String> result = new ArrayList<>();
                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder()
                        .url("https://jsonplaceholder.typicode.com/posts")
                        .build();
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String json = response.body().string();
                        String[] parts = json.split("\\\"title\\\"");
                        for (int i = 1; i < parts.length && i <= 10; i++) {
                            String title = parts[i].split(",")[0]
                                    .replaceAll("[\\\\\"{}]", "")
                                    .trim();
                            result.add(title);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return result;
            }

            @Override
            protected void onPostExecute(List<String> titles) {
                if (titles.isEmpty()) {
                    Toast.makeText(MainActivity.this, getString(R.string.fetch_error), Toast.LENGTH_SHORT).show();
                } else {
                    noteAdapter.setNotes(convertToNotes(titles));
                }
            }
        }.execute();
    }

    private List<Note> convertToNotes(List<String> titles) {
        List<Note> list = new ArrayList<>();
        for (String t : titles) {
            Note n = new Note();
            n.title = t;
            n.content = "";
            list.add(n);
        }
        return list;
    }

    // --- Room entity, DAO and database ---
    @Entity
    public static class Note {
        @PrimaryKey(autoGenerate = true)
        public int id;
        public String title;
        public String content;
    }

    @Dao
    public interface NoteDao {
        @Query("SELECT * FROM Note")
        List<Note> getAll();

        @Insert
        void insert(Note note);
    }

    @Database(entities = {Note.class}, version = 1, exportSchema = false)
    public abstract static class NoteDatabase extends RoomDatabase {
        public abstract NoteDao noteDao();
    }

    // --- RecyclerView Adapter using built‑in layout ---
    public static class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {
        private List<Note> notes;

        public NoteAdapter(List<Note> notes) {
            this.notes = notes;
        }

        public void setNotes(List<Note> notes) {
            this.notes = notes;
            notifyDataSetChanged();
        }

        @Override
        public NoteViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new NoteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(NoteViewHolder holder, int position) {
            Note note = notes.get(position);
            holder.title.setText(note.title);
            holder.content.setText(note.content);
        }

        @Override
        public int getItemCount() {
            return notes.size();
        }

        static class NoteViewHolder extends RecyclerView.ViewHolder {
            TextView title;
            TextView content;
            NoteViewHolder(View itemView) {
                super(itemView);
                title = itemView.findViewById(android.R.id.text1);
                content = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
