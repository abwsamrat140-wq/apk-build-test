package com.mahmoud.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.*;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoteAdapter adapter;
    private NoteDatabase db;

    private static final int REQUEST_IMAGE_CAPTURE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recycler_notes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter();
        recyclerView.setAdapter(adapter);

        // Simple Room database (allowMainThreadQueries for demo only)
        db = Room.databaseBuilder(getApplicationContext(),
                NoteDatabase.class, "notes_db").allowMainThreadQueries().build();

        loadNotes();

        MaterialButton btnCamera = findViewById(R.id.btn_camera);
        btnCamera.setOnClickListener(v -> openCamera());

        MaterialButton btnFetch = findViewById(R.id.btn_fetch);
        btnFetch.setOnClickListener(v -> fetchDataFromInternet());
    }

    private void loadNotes() {
        List<Note> notes = db.noteDao().getAll();
        adapter.setNotes(notes);
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } else {
            Toast.makeText(this, getString(R.string.camera_not_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchDataFromInternet() {
        // Placeholder for network call – replace with Retrofit/Volley in production
        new AsyncTask<Void, Void, List<String>>() {
            @Override
            protected List<String> doInBackground(Void... voids) {
                try { Thread.sleep(2000); } catch (InterruptedException e) { /* ignore */ }
                return java.util.Arrays.asList("عنصر 1", "عنصر 2", "عنصر 3");
            }

            @Override
            protected void onPostExecute(List<String> data) {
                Toast.makeText(MainActivity.this, "تم جلب البيانات", Toast.LENGTH_SHORT).show();
                // In a real app you would show this data in another RecyclerView or Activity
            }
        }.execute();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            // For demo we just show a toast. Real implementation would handle the Bitmap.
            Toast.makeText(this, getString(R.string.photo_captured), Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Room entities & DAO ----------
    @Entity
    public static class Note {
        @PrimaryKey(autoGenerate = true)
        public int id;

        @ColumnInfo(name = "title")
        public String title;

        @ColumnInfo(name = "content")
        public String content;
    }

    @Dao
    public interface NoteDao {
        @Query("SELECT * FROM note")
        List<Note> getAll();

        @Insert
        void insert(Note note);
    }

    @Database(entities = {Note.class}, version = 1)
    public abstract static class NoteDatabase extends RoomDatabase {
        public abstract NoteDao noteDao();
    }

    // ---------- RecyclerView Adapter ----------
    private static class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {
        private List<Note> notes = new ArrayList<>();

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
