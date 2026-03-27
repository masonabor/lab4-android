package com.example.lab4.ui.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.database.AppDatabase;
import com.example.lab4.persistence.Playlist;
import com.example.lab4.persistence.PlaylistWithMedia;
import com.example.lab4.ui.PlaylistAdapter;

import java.util.List;
import java.util.concurrent.Executors;

public class PlaylistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button createBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);

        recyclerView = findViewById(R.id.recyclerView);
        createBtn = findViewById(R.id.createPlaylist);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadPlaylists();

        createBtn.setOnClickListener(v -> showCreateDialog());
    }

    private void loadPlaylists() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<PlaylistWithMedia> playlists = db.playlistDao().getPlaylists();

            runOnUiThread(() -> {
                recyclerView.setAdapter(new PlaylistAdapter(playlists));
            });
        });
    }

    private void showCreateDialog() {
        EditText input = new EditText(this);

        new AlertDialog.Builder(this)
                .setTitle("New Playlist")
                .setView(input)
                .setPositiveButton("Create", (dialog, which) -> {

                    String name = input.getText().toString();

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
}