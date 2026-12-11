package com.mahmoud.app;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Dao;
import androidx.room.Database;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.PrimaryKey;
import androidx.room.Query;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoteAdapter noteAdapter;
    private NoteDatabase db;
    private File pendingPhoto;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnFetch = findViewById(R.id.btnFetch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new NoteAdapter(new ArrayList<>());
        recyclerView.setAdapter(noteAdapter);

        db = Room.databaseBuilder(getApplicationContext(), NoteDatabase.class, "notes-db")
                .allowMainThreadQueries()
                .build();
        loadNotes();

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || pendingPhoto == null) {
                        return;
                    }
                    Note note = new Note();
                    note.title = getString(R.string.camera);
                    note.content = pendingPhoto.getAbsolutePath();
                    db.noteDao().insert(note);
                    pendingPhoto = null;
                    loadNotes();
                });

        btnCamera.setOnClickListener(v -> {
            pendingPhoto = FileShare.newImageFile(this);
            cameraLauncher.launch(FileShare.cameraIntent(this, pendingPhoto));
        });

        btnFetch.setOnClickListener(v -> fetchData());
    }

    private void loadNotes() {
        List<Note> notes = db.noteDao().getAll();
        noteAdapter.setNotes(notes);
    }

    private void fetchData() {
        new AsyncTask<Void, Void, List<String>>() {
            @Override
            protected List<String> doInBackground(Void... voids) {
                List<String> titles = new ArrayList<>();
                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder()
                        .url("https://jsonplaceholder.typicode.com/posts")
                        .build();
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String json = response.body().string();
                        String[] parts = json.split("\"title\"");
                        for (int i = 1; i < parts.length && i <= 10; i++) {
                            String title = parts[i].split(",")[0].replaceAll("[\\\\\"{}]", "").trim();
                            titles.add(title);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return titles;
            }

            @Override
            protected void onPostExecute(List<String> titles) {
                if (titles.isEmpty()) {
                    Toast.makeText(MainActivity.this, getString(R.string.fetch_error), Toast.LENGTH_SHORT).show();
                    return;
                }
                List<Note> notes = new ArrayList<>();
                for (String title : titles) {
                    Note note = new Note();
                    note.title = title;
                    note.content = "";
                    notes.add(note);
                }
                noteAdapter.setNotes(notes);
            }
        }.execute();
    }

    @Entity
    public static class Note {
        @PrimaryKey(autoGenerate = true)
        public int id;
        public String title;
        public String content;
    }

    @Dao
    public interface NoteDao {
        @Query("SELECT * FROM Note ORDER BY id DESC")
        List<Note> getAll();

        @Insert
        void insert(Note note);
    }

    @Database(entities = {Note.class}, version = 1, exportSchema = false)
    public abstract static class NoteDatabase extends RoomDatabase {
        public abstract NoteDao noteDao();
    }

    public static class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

        private List<Note> notes;

        NoteAdapter(List<Note> notes) {
            this.notes = notes;
        }

        void setNotes(List<Note> notes) {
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
