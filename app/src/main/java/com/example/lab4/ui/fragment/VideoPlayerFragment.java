package com.example.lab4.ui.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.example.lab4.R;
import com.example.lab4.service.PlayerService;
import com.example.lab4.utils.PathUtil;

public class VideoPlayerFragment extends Fragment {

    private ExoPlayer player;
    private PlayerView playerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video_player, container, false);
        playerView = view.findViewById(R.id.playerView);

        String path = PathUtil.extractPath(getArguments());
        if (path == null || path.isBlank()) {
            Toast.makeText(requireContext(), "Посилання на файл пусте", Toast.LENGTH_SHORT).show();
            return view;
        }

        Intent stopAudioIntent = new Intent(requireContext(), PlayerService.class);
        stopAudioIntent.setAction(PlayerService.ACTION_STOP);
        requireContext().startService(stopAudioIntent);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build();

        player = new ExoPlayer.Builder(requireContext()).build();
        player.setAudioAttributes(audioAttributes, true);
        player.setVolume(1f);

        playerView.setPlayer(player);
        playerView.setUseController(true);

        MediaItem item = MediaItem.fromUri(Uri.parse(path));
        player.setMediaItem(item);
        player.prepare();
        player.play();

        return view;
    }

    @Override
    public void onStop() {
        super.onStop();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    public void onDestroyView() {
        if (playerView != null) {
            playerView.setPlayer(null);
        }
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroyView();
    }
}