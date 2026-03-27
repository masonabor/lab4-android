package com.example.lab4.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.lab4.R;
import com.example.lab4.ui.model.MediaItemModel;
import com.example.lab4.viewModel.PlayerViewModel;

public class AudioPlayerFragment extends PlayerAction {

    private PlayerViewModel playerViewModel;
    private View root;
    private TextView title;
    private TextView subtitle;
    private ImageButton playPause;
    private ImageButton next;
    private ImageButton prev;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_audio_player, container, false);
        title = root.findViewById(R.id.audioTitle);
        subtitle = root.findViewById(R.id.audioSubtitle);
        playPause = root.findViewById(R.id.btnPlayPause);
        next = root.findViewById(R.id.btnNext);
        prev = root.findViewById(R.id.btnPrev);

        playerViewModel = new ViewModelProvider(requireActivity()).get(PlayerViewModel.class);
        observeState();
        bindActions();
        return root;
    }

    private void observeState() {
        playerViewModel.getCurrentItem().observe(getViewLifecycleOwner(), this::renderCurrentItem);
        playerViewModel.getIsPlaying().observe(getViewLifecycleOwner(), playing -> {
            int icon = Boolean.TRUE.equals(playing)
                    ? android.R.drawable.ic_media_pause
                    : android.R.drawable.ic_media_play;
            playPause.setImageResource(icon);
        });
    }

    private void bindActions() {
        playPause.setOnClickListener(v -> {
            Boolean playing = playerViewModel.getIsPlaying().getValue();
            MediaItemModel current = playerViewModel.getCurrentItem().getValue();
            if (current == null) return;

            if (Boolean.TRUE.equals(playing)) {
                pause();
                playerViewModel.setPlaying(false);
            } else {
                resume();
                playerViewModel.setPlaying(true);
            }
        });

        next.setOnClickListener(v -> {
            MediaItemModel item = playerViewModel.next();
            if (item != null) {
                play(item.uri);
            }
        });

        prev.setOnClickListener(v -> {
            MediaItemModel item = playerViewModel.previous();
            if (item != null) {
                play(item.uri);
            }
        });
    }

    private void renderCurrentItem(MediaItemModel item) {
        if (item == null || !item.isAudio()) {
            root.setVisibility(View.GONE);
            return;
        }
        root.setVisibility(View.VISIBLE);
        title.setText(item.name != null ? item.name : "Audio file");
        String artist = (item.artist == null || item.artist.isBlank()) ? "Unknown artist" : item.artist;
        subtitle.setText(artist);
    }
}
