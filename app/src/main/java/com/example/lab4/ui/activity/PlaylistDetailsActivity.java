package com.example.lab4.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.database.AppDatabase;
import com.example.lab4.persistence.Media;
import com.example.lab4.persistence.PlaylistWithMedia;
import com.example.lab4.ui.MediaAdapter;
import com.example.lab4.ui.fragment.AudioPlayerFragment;
import com.example.lab4.ui.model.MediaItemModel;
import com.example.lab4.utils.IntentUtils;
import com.example.lab4.viewModel.PlayerViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class PlaylistDetailsActivity extends AppCompatActivity {

    private int playlistId;
    private PlayerViewModel playerViewModel;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_playlist_details);

        View root = findViewById(R.id.playlistDetailsRoot);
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

        playlistId = getIntent().getIntExtra("playlistId", -1);
        String playlistName = getIntent().getStringExtra("playlistName");

        TextView title = findViewById(R.id.playlistTitle);
        Button shuffle = findViewById(R.id.shufflePlaylist);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        playerViewModel = new ViewModelProvider(this).get(PlayerViewModel.class);
        title.setText(playlistName);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.audioPlayerContainer, new AudioPlayerFragment())
                    .commit();
        }

        loadPlaylist();
        shuffle.setOnClickListener(v -> {
            playerViewModel.shuffle();
            loadPlaylist();
        });
    }

    private void loadPlaylist() {
        Executors.newSingleThreadExecutor().execute(() -> {
            PlaylistWithMedia playlist = AppDatabase.getInstance(this).playlistDao().getPlaylist(playlistId);
            List<MediaItemModel> items = new ArrayList<>();
            if (playlist != null && playlist.mediaList != null) {
                for (Media media : playlist.mediaList) {
                    MediaItemModel item = new MediaItemModel();
                    item.uri = media.uri;
                    item.name = media.name;
                    item.type = media.type;
                    item.artist = "Playlist track";
                    items.add(item);
                }
            }
            runOnUiThread(() -> recyclerView.setAdapter(new MediaAdapter(
                    items,
                    item -> {
                        playerViewModel.setQueue(items, items.indexOf(item));
                        IntentUtils.playAudio(this, item.uri);
                    },
                    item -> {}
            )));
        });
    }
}
