package com.mahmoud.app;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.ColumnInfo;
import androidx.room.Dao;
import androidx.room.Database;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.PrimaryKey;
import androidx.room.Query;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private FragmentContainerView fragmentContainer;
    private final NotesViewModel notesViewModel = new NotesViewModel();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_navigation);
        fragmentContainer = findViewById(R.id.fragment_container);

        // Default fragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new NotesFragment())
                .commit();

        bottomNav.setOnNavigationItemSelectedListener(this::onNavItemSelected);
    }

    private boolean onNavItemSelected(@NonNull MenuItem item) {
        Fragment selected = null;
        switch (item.getItemId()) {
            case R.id.nav_notes:
                selected = new NotesFragment();
                break;
            case R.id.nav_camera:
                selected = new CameraFragment();
                break;
            case R.id.nav_network:
                selected = new NetworkFragment();
                break;
        }
        if (selected != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, selected)
                    .commit();
            return true;
        }
        return false;
    }

    // ---------- Notes ----------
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
        @Query("SELECT * FROM note ORDER BY id DESC")
        LiveData<List<Note>> getAll();

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void insert(Note note);
    }

    @Database(entities = {Note.class}, version = 1, exportSchema = false)
    public abstract static class AppDatabase extends RoomDatabase {
        public abstract NoteDao noteDao();
    }

    public static class NotesRepository {
        private final NoteDao noteDao;
        private final LiveData<List<Note>> allNotes;

        public NotesRepository(AppCompatActivity activity) {
            AppDatabase db = Room.databaseBuilder(activity, AppDatabase.class, "notes-db")
                    .fallbackToDestructiveMigration()
                    .build();
            noteDao = db.noteDao();
            allNotes = noteDao.getAll();
        }

        LiveData<List<Note>> getAllNotes() {
            return allNotes;
        }

        void insert(Note note) {
            Executors.newSingleThreadExecutor().execute(() -> noteDao.insert(note));
        }
    }

    public static class NotesViewModel extends ViewModel {
        private NotesRepository repository;
        private LiveData<List<Note>> notes;

        public void init(AppCompatActivity activity) {
            if (repository == null) {
                repository = new NotesRepository(activity);
                notes = repository.getAllNotes();
            }
        }

        LiveData<List<Note>> getNotes() {
            return notes;
        }

        void addNote(String title, String content) {
            Note n = new Note();
            n.title = title;
            n.content = content;
            repository.insert(n);
        }
    }

    public static class NotesFragment extends Fragment {
        private RecyclerView recyclerView;
        private NotesAdapter adapter;
        private NotesViewModel vm;
        private FloatingActionButton fabAdd;

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            ConstraintLayout root = new ConstraintLayout(requireContext());
            root.setId(View.generateViewId());

            recyclerView = new RecyclerView(requireContext());
            recyclerView.setId(View.generateViewId());
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new NotesAdapter();
            recyclerView.setAdapter(adapter);

            fabAdd = new FloatingActionButton(requireContext());
            fabAdd.setId(View.generateViewId());
            fabAdd.setImageResource(android.R.drawable.ic_input_add);
            fabAdd.setOnClickListener(v -> showAddDialog());

            root.addView(recyclerView, new ConstraintLayout.LayoutParams(0, 0));
            root.addView(fabAdd, new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT));

            ConstraintSet set = new ConstraintSet();
            set.clone(root);
            set.connect(recyclerView.getId(), ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP);
            set.connect(recyclerView.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);
            set.connect(recyclerView.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
            set.connect(recyclerView.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);

            set.connect(fabAdd.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 32);
            set.connect(fabAdd.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 32);
            set.applyTo(root);

            return root;
        }

        @Override
        public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            vm = ((MainActivity) requireActivity()).notesViewModel;
            vm.init((AppCompatActivity) requireActivity());
            vm.getNotes().observe(getViewLifecycleOwner(), notes -> adapter.setNotes(notes));
        }

        private void showAddDialog() {
            // Simple dialog using Material components
            final com.google.android.material.textfield.TextInputLayout titleLayout = new com.google.android.material.textfield.TextInputLayout(requireContext());
            titleLayout.setHint(getString(R.string.note_title));
            final com.google.android.material.textfield.TextInputEditText titleEdit = new com.google.android.material.textfield.TextInputEditText(requireContext());
            titleLayout.addView(titleEdit);

            final com.google.android.material.textfield.TextInputLayout contentLayout = new com.google.android.material.textfield.TextInputLayout(requireContext());
            contentLayout.setHint(getString(R.string.note_content));
            final com.google.android.material.textfield.TextInputEditText contentEdit = new com.google.android.material.textfield.TextInputEditText(requireContext());
            contentLayout.addView(contentEdit);

            androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.add_note))
                    .setView(titleLayout)
                    .setView(contentLayout) // will replace previous view, so we create a container
                    .setPositiveButton(getString(R.string.save), (d, which) -> {
                        String title = titleEdit.getText() != null ? titleEdit.getText().toString() : "";
                        String content = contentEdit.getText() != null ? contentEdit.getText().toString() : "";
                        vm.addNote(title, content);
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            // To show both fields we need a custom layout
            LinearLayout container = new LinearLayout(requireContext());
            container.setOrientation(LinearLayout.VERTICAL);
            container.addView(titleLayout);
            container.addView(contentLayout);
            dialog.setView(container);
            dialog.show();
        }

        private static class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteVH> {
            private List<Note> notes = new ArrayList<>();

            void setNotes(List<Note> data) {
                notes = data != null ? data : new ArrayList<>();
                notifyDataSetChanged();
            }

            @NonNull
            @Override
            public NoteVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                CardView card = new CardView(parent.getContext());
                card.setUseCompatPadding(true);
                card.setContentPadding(24, 24, 24, 24);
                card.setRadius(12);
                LinearLayout layout = new LinearLayout(parent.getContext());
                layout.setOrientation(LinearLayout.VERTICAL);
                TextView title = new TextView(parent.getContext());
                title.setTextSize(18);
                title.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView content = new TextView(parent.getContext());
                content.setTextSize(14);
                layout.addView(title);
                layout.addView(content);
                card.addView(layout);
                return new NoteVH(card, title, content);
            }

            @Override
            public void onBindViewHolder(@NonNull NoteVH holder, int position) {
                Note n = notes.get(position);
                holder.title.setText(n.title);
                holder.content.setText(n.content);
            }

            @Override
            public int getItemCount() {
                return notes.size();
            }

            static class NoteVH extends RecyclerView.ViewHolder {
                TextView title, content;
                NoteVH(@NonNull View itemView, TextView title, TextView content) {
                    super(itemView);
                    this.title = title;
                    this.content = content;
                }
            }
        }
    }

    // ---------- Camera ----------
    public static class CameraFragment extends Fragment {
        private ImageView imageView;
        private ActivityResultLauncher<Intent> cameraLauncher;
        private ActivityResultLauncher<String> pickLauncher;

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            ConstraintLayout root = new ConstraintLayout(requireContext());
            root.setId(View.generateViewId());

            imageView = new ImageView(requireContext());
            imageView.setId(View.generateViewId());
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setBackgroundResource(R.drawable.ic_placeholder);

            MaterialButton btnCamera = new MaterialButton(requireContext());
            btnCamera.setId(View.generateViewId());
            btnCamera.setText(getString(R.string.take_photo));
            btnCamera.setIconResource(R.drawable.ic_camera);
            btnCamera.setOnClickListener(v -> launchCamera());

            MaterialButton btnPick = new MaterialButton(requireContext());
            btnPick.setId(View.generateViewId());
            btnPick.setText(getString(R.string.pick_image));
            btnPick.setIconResource(R.drawable.ic_gallery);
            btnPick.setOnClickListener(v -> launchPicker());

            root.addView(imageView, new ConstraintLayout.LayoutParams(0, 0));
            root.addView(btnCamera, new ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT));
            root.addView(btnPick, new ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT));

            ConstraintSet set = new ConstraintSet();
            set.clone(root);
            set.connect(imageView.getId(), ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP, 16);
            set.connect(imageView.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16);
            set.connect(imageView.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16);
            set.constrainHeight(imageView.getId(), 0);
            set.setDimensionRatio(imageView.getId(), "H,16:9");

            set.connect(btnCamera.getId(), ConstraintSet.TOP, imageView.getId(), ConstraintSet.BOTTOM, 24);
            set.connect(btnCamera.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 32);
            set.connect(btnCamera.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 32);

            set.connect(btnPick.getId(), ConstraintSet.TOP, btnCamera.getId(), ConstraintSet.BOTTOM, 16);
            set.connect(btnPick.getId(), ConstraintSet.START, btnCamera.getId(), ConstraintSet.START);
            set.connect(btnPick.getId(), ConstraintSet.END, btnCamera.getId(), ConstraintSet.END);

            set.applyTo(root);

            registerLaunchers();
            return root;
        }

        private void registerLaunchers() {
            cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == AppCompatActivity.RESULT_OK) {
                    Uri uri = FileShare.uriFor(requireContext(), FileShare.lastImageFile(requireContext()));
                    imageView.setImageURI(uri);
                }
            });

            pickLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageView.setImageURI(uri);
                }
            });
        }

        private void launchCamera() {
            Intent intent = FileShare.cameraIntent(requireContext(), FileShare.newImageFile(requireContext()));
            cameraLauncher.launch(intent);
        }

        private void launchPicker() {
            pickLauncher.launch("image/*");
        }
    }

    // ---------- Network ----------
    public static class NetworkFragment extends Fragment {
        private RecyclerView recyclerView;
        private NetworkAdapter adapter;
        private ProgressBar progressBar;
        private MaterialButton btnFetch;

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            ConstraintLayout root = new ConstraintLayout(requireContext());
            root.setId(View.generateViewId());

            progressBar = new ProgressBar(requireContext());
            progressBar.setId(View.generateViewId());
            progressBar.setVisibility(View.GONE);

            btnFetch = new MaterialButton(requireContext());
            btnFetch.setId(View.generateViewId());
            btnFetch.setText(getString(R.string.fetch_data));
            btnFetch.setOnClickListener(v -> fetchData());

            recyclerView = new RecyclerView(requireContext());
            recyclerView.setId(View.generateViewId());
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new NetworkAdapter();
            recyclerView.setAdapter(adapter);

            root.addView(btnFetch, new ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT));
            root.addView(progressBar, new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT));
            root.addView(recyclerView, new ConstraintLayout.LayoutParams(0, 0));

            ConstraintSet set = new ConstraintSet();
            set.clone(root);
            set.connect(btnFetch.getId(), ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP, 16);
            set.connect(btnFetch.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16);
            set.connect(btnFetch.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16);

            set.connect(progressBar.getId(), ConstraintSet.TOP, btnFetch.getId(), ConstraintSet.BOTTOM, 16);
            set.connect(progressBar.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
            set.connect(progressBar.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);

            set.connect(recyclerView.getId(), ConstraintSet.TOP, progressBar.getId(), ConstraintSet.BOTTOM, 16);
            set.connect(recyclerView.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 16);
            set.connect(recyclerView.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16);
            set.connect(recyclerView.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16);
            set.applyTo(root);

            return root;
        }

        private void fetchData() {
            progressBar.setVisibility(View.VISIBLE);
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    URL url = new URL("https://jsonplaceholder.typicode.com/posts");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        sb.append(line);
                    }
                    in.close();
                    // Very simple JSON parsing (not production ready)
                    List<String> titles = new ArrayList<>();
                    String json = sb.toString();
                    String[] parts = json.split("\{\"userId\":");
                    for (int i = 1; i < parts.length; i++) {
                        int start = parts[i].indexOf("\"title\":\"") + 9;
                        int end = parts[i].indexOf("\"", start);
                        if (start > 8 && end > start) {
                            titles.add(parts[i].substring(start, end));
                        }
                    }
                    requireActivity().runOnUiThread(() -> {
                        adapter.setData(titles);
                        progressBar.setVisibility(View.GONE);
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> progressBar.setVisibility(View.GONE));
                }
            });
        }

        private static class NetworkAdapter extends RecyclerView.Adapter<NetworkAdapter.VH> {
            private List<String> data = new ArrayList<>();

            void setData(List<String> list) {
                data = list;
                notifyDataSetChanged();
            }

            @NonNull
            @Override
            public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                CardView card = new CardView(parent.getContext());
                card.setUseCompatPadding(true);
                card.setRadius(12);
                card.setContentPadding(24, 24, 24, 24);
                TextView tv = new TextView(parent.getContext());
                tv.setTextSize(16);
                card.addView(tv);
                return new VH(card, tv);
            }

            @Override
            public void onBindViewHolder(@NonNull VH holder, int position) {
                holder.textView.setText(data.get(position));
            }

            @Override
            public int getItemCount() {
                return data.size();
            }

            static class VH extends RecyclerView.ViewHolder {
                TextView textView;
                VH(@NonNull View itemView, TextView tv) {
                    super(itemView);
                    textView = tv;
                }
            }
        }
    }
}
