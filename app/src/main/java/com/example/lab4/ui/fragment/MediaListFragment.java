package com.example.lab4.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.repository.MediaRepository;
import com.example.lab4.ui.MediaAdapter;
import com.example.lab4.ui.activity.PlaylistActivity;
import com.example.lab4.ui.model.MediaItemModel;
import com.example.lab4.viewModel.MediaViewModel;

import java.util.List;
import java.util.concurrent.Executors;

public class MediaListFragment extends Fragment {

    private MediaViewModel viewModel;
    private RecyclerView recyclerView;
    private Button playlistsBtn;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        playlistsBtn = view.findViewById(R.id.openPlaylists);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        viewModel = new ViewModelProvider(this).get(MediaViewModel.class);

        observeMedia();

        playlistsBtn.setOnClickListener(v -> {
            Log.d("TEST", "onCreateView: ");
            Intent intent = new Intent(getContext(), PlaylistActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void observeMedia() {
        viewModel.getAllMedia().observe(getViewLifecycleOwner(), list -> {
            recyclerView.setAdapter(new MediaAdapter(list, this::openPlayer));
        });
    }

    private void openPlayer(MediaItemModel item) {
        Fragment fragment;

        if (item.type.equals("audio")) {
            fragment = new AudioPlayerFragment();
        } else {
            fragment = new VideoPlayerFragment();
        }

        Bundle bundle = new Bundle();
        bundle.putString("path", item.uri);
        fragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit();
    }
}