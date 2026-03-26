package com.example.lab4.ui.fragment;

import android.content.Intent;

import androidx.fragment.app.Fragment;
import com.example.lab4.service.PlayerService;

abstract class PlayerAction extends Fragment {

    protected void play(String path) {
        Intent intent = new Intent(requireContext(), PlayerService.class);
        intent.setAction(PlayerService.ACTION_PLAY);
        intent.putExtra(PlayerService.EXTRA_URI, path);
        requireContext().startForegroundService(intent);
    }

    protected void pause() {
        Intent intent = new Intent(requireContext(), PlayerService.class);
        intent.setAction(PlayerService.ACTION_PAUSE);
        requireContext().startService(intent);
    }

    protected void resume() {
        Intent intent = new Intent(requireContext(), PlayerService.class);
        intent.setAction(PlayerService.ACTION_RESUME);
        requireContext().startService(intent);
    }

    protected void stop() {
        Intent intent = new Intent(requireContext(), PlayerService.class);
        intent.setAction(PlayerService.ACTION_STOP);
        requireContext().startService(intent);
    }
}
