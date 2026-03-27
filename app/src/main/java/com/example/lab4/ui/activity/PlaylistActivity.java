package com.example.lab4.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.database.AppDatabase;
import com.example.lab4.persistence.Playlist;
import com.example.lab4.persistence.PlaylistWithMedia;
import com.example.lab4.ui.PlaylistAdapter;
import com.example.lab4.ui.fragment.AudioPlayerFragment;

import java.util.List;
import java.util.concurrent.Executors;

public class PlaylistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button createBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_playlist);

        View root = findViewById(R.id.playlistRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() |
                            WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, 0);
            View audioBar = findViewById(R.id.audioPlayerContainer);
            if (audioBar != null) {
                audioBar.setPadding(0, 0, 0, bars.bottom);
            }
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerView);
        createBtn = findViewById(R.id.createPlaylist);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.audioPlayerContainer, new AudioPlayerFragment())
                    .commit();
        }

        loadPlaylists();
        createBtn.setOnClickListener(v -> showCreateDialog());
    }

    private void loadPlaylists() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<PlaylistWithMedia> playlists = db.playlistDao().getPlaylists();
            runOnUiThread(() -> recyclerView.setAdapter(new PlaylistAdapter(playlists, this)));
        });
    }

    private void showCreateDialog() {
        EditText input = new EditText(this);
        new AlertDialog.Builder(this)
                .setTitle("New playlist")
                .setView(input)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) return;
                    Executors.newSingleThreadExecutor().execute(() -> {
                        AppDatabase db = AppDatabase.getInstance(this);
                        Playlist playlist = new Playlist();
                        playlist.name = name;
                        db.playlistDao().insertPlaylist(playlist);
                        runOnUiThread(this::loadPlaylists);
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlaylists();
    }
}
