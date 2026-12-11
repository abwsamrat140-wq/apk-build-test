package com.test.mini;
import android.app.Activity;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/* --------------------------- Room Entities & DAO --------------------------- */
@Entity(tableName = "notes")
class Note {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "content")
    public String content;

    @ColumnInfo(name = "image_uri")
    public String imageUri; // يمكن أن تكون null إذا لا توجد صورة
}

@Dao
interface NoteDao {
    @Insert
    void insert(Note note);

    @Query("SELECT * FROM notes ORDER BY id DESC")
    LiveData<List<Note>> getAllNotes();

    @Delete
    void delete(Note note);
}

@Database(entities = {Note.class}, version = 1, exportSchema = false)
abstract class NoteDatabase extends RoomDatabase {
    public abstract NoteDao noteDao();

    private static volatile NoteDatabase INSTANCE;

    static NoteDatabase getInstance(final android.content.Context context) {
        if (INSTANCE == null) {
            synchronized (NoteDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            NoteDatabase.class, "notes_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

/* --------------------------- Network Model --------------------------- */
class Post {
    public int userId;
    public int id;
    public String title;
    public String body;
}

/* --------------------------- RecyclerView Adapters --------------------------- */
class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteVH> {
    private List<Note> notes = new ArrayList<>();
    private final android.content.Context ctx;
    private final NoteDao dao;

    NotesAdapter(android.content.Context ctx, NoteDao dao) {
        this.ctx = ctx;
        this.dao = dao;
    }

    void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteVH holder, int position) {
        Note note = notes.get(position);
        holder.title.setText(note.title);
        holder.content.setText(note.content);
        if (note.imageUri != null) {
            holder.image.setImageURI(Uri.parse(note.imageUri));
            holder.image.setVisibility(View.VISIBLE);
        } else {
            holder.image.setVisibility(View.GONE);
        }

        holder.itemView.setOnLongClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> dao.delete(note));
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteVH extends RecyclerView.ViewHolder {
        TextView title, content;
        ImageView image;

        NoteVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            content = itemView.findViewById(R.id.tvContent);
            image = itemView.findViewById(R.id.ivNoteImage);
        }
    }
}

class PostsAdapter extends RecyclerView.Adapter<PostsAdapter.PostVH> {
    private List<Post> posts = new ArrayList<>();

    void setPosts(List<Post> posts) {
        this.posts = posts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post, parent, false);
        return new PostVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PostVH holder, int position) {
        Post p = posts.get(position);
        holder.title.setText(p.title);
        holder.body.setText(p.body);
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class PostVH extends RecyclerView.ViewHolder {
        TextView title, body;

        PostVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvPostTitle);
            body = itemView.findViewById(R.id.tvPostBody);
        }
    }
}

/* --------------------------- Main Activity --------------------------- */
public class MainActivity extends Activity {

    private static final int REQUEST_CAMERA_PERMISSION = 100;

    private RecyclerView rvNotes, rvPosts;
    private NotesAdapter notesAdapter;
    private PostsAdapter postsAdapter;
    private Button btnCamera, btnFetch;

    private NoteDao noteDao;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private Uri cameraImageUri; // لتخزين مسار الصورة الملتقطة

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

		// إعداد القواعد
        noteDao = NoteDatabase.getInstance(this).noteDao();

        // ربط الواجهات
        rvNotes = findViewById(R.id.rvNotes);
        rvPosts = findViewById(R.id.rvPosts);
        btnCamera = findViewById(R.id.btnCamera);
        btnFetch = findViewById(R.id.btnFetch);

        // إعداد RecyclerViews
        notesAdapter = new NotesAdapter(this, noteDao);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        rvNotes.setAdapter(notesAdapter);

        postsAdapter = new PostsAdapter();
        rvPosts.setLayoutManager(new LinearLayoutManager(this));
        rvPosts.setAdapter(postsAdapter);

        // مراقبة ملاحظات الـ Room
        noteDao.getAllNotes().observe(this, notesAdapter::setNotes);

        // زر الكاميرا
        btnCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION);
            } else {
                launchCamera();
            }
        });

        // زر جلب البيانات من الإنترنت
        btnFetch.setOnClickListener(v -> fetchPostsFromInternet());

        // مُستقبل نتيجة الكاميرا
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean success) {
                        if (success && cameraImageUri != null) {
                            // حفظ ملاحظة جديدة مع مسار الصورة
                            Executors.newSingleThreadExecutor().execute(() -> {
                                Note note = new Note();
                                note.title = "صورة جديدة";
                                note.content = "تم التقاط صورة من الكاميرا";
                                note.imageUri = cameraImageUri.toString();
                                noteDao.insert(note);
                            });
                        }
                    }
                });
    }

    private void launchCamera() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_" + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        cameraImageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        cameraLauncher.launch(cameraImageUri);
    }

    private void fetchPostsFromInternet() {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://jsonplaceholder.typicode.com/posts")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> android.widget.Toast.makeText(MainActivity.this,
                        "فشل تحميل البيانات", android.widget.Toast.LENGTH_SHORT).show());
            }

            @Override public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    onFailure(call, new IOException("Unexpected code " + response));
                    return;
                }
                String json = response.body().string();
                Type listType = new TypeToken<ArrayList<Post>>(){}.getType();
                List<Post> posts = new Gson().fromJson(json, listType);
                runOnUiThread(() -> postsAdapter.setPosts(posts));
            }
        });
    }

    // معالجة طلب صلاحية الكاميرا
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                android.widget.Toast.makeText(this, "الصلاحية غير ممنوحة", android.widget.Toast.LENGTH_SHORT).show();
            }
        }
    }
}
