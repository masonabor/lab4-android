package com.example.lab4.ui.fragment;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.example.lab4.R;
import com.example.lab4.utils.PathUtil;

public class VideoPlayerFragment extends Fragment {

    private ExoPlayer player;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video_player, container, false);

        PlayerView playerView = view.findViewById(R.id.playerView);

        String path = PathUtil.extractPath(getArguments());

        if (path == null || path.isBlank()) {
            Toast.makeText(requireContext(), "Посилання на файл пусте", Toast.LENGTH_SHORT).show();
            return view;
        }

        player = new ExoPlayer.Builder(requireContext()).build();
        playerView.setPlayer(player);

        MediaItem item = MediaItem.fromUri(Uri.parse(path));
        player.setMediaItem(item);
        player.prepare();
        player.play();

        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (player != null) {
            player.release();
            player = null;
        }
    }
}