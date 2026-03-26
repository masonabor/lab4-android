package com.example.lab4.ui.fragment;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.example.lab4.R;

public class PlayerFragment extends Fragment {

    private String path;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        path = getArguments().getString("path");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_player, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {

        Uri uri = Uri.parse(path);
        String type = requireContext().getContentResolver().getType(uri);

        Fragment target;

        if (type != null && type.startsWith("audio")) {
            target = new AudioPlayerFragment();
        } else {
            target = new VideoPlayerFragment();
        }

        Bundle bundle = new Bundle();
        bundle.putString("path", path);
        target.setArguments(bundle);

        getChildFragmentManager()
                .beginTransaction()
                .replace(R.id.player_container, target)
                .commit();
    }
}