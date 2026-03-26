package com.example.lab4.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.lab4.R;
import com.example.lab4.utils.PathUtil;

public class AudioPlayerFragment extends PlayerAction {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_audio_player, container, false);

        Button play = view.findViewById(R.id.play);
        Button pause = view.findViewById(R.id.pause);

        String path = PathUtil.extractPath(getArguments());

        if (path == null || path.isBlank()) {
            Toast.makeText(requireContext(), "Посилання на файл пусте", Toast.LENGTH_SHORT).show();
            return view;
        }

        play(path);

        play.setOnClickListener(v -> resume());
        pause.setOnClickListener(v -> pause());

        return view;
    }
}