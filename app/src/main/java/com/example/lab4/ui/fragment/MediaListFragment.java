package com.example.lab4.ui.fragment;

import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.lab4.R;
import com.example.lab4.ui.MediaAdapter;
import com.example.lab4.ui.activity.PlaylistActivity;
import com.example.lab4.ui.model.MediaItemModel;
import com.example.lab4.utils.IntentUtils;
import com.example.lab4.viewModel.MediaViewModel;
import com.example.lab4.viewModel.PlayerViewModel;

import java.util.ArrayList;
import java.util.List;

public class MediaListFragment extends Fragment {

    private MediaViewModel mediaViewModel;
    private PlayerViewModel playerViewModel;
    private RecyclerView recyclerView;
    private Button playlistsBtn;
    private Button showAudioBtn;
    private Button showVideoBtn;
    private Button loadFromInternetBtn;
    private final List<MediaItemModel> currentItems = new ArrayList<>();
    private String currentFilter = "audio";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        playlistsBtn = view.findViewById(R.id.openPlaylists);
        showAudioBtn = view.findViewById(R.id.showAudio);
        showVideoBtn = view.findViewById(R.id.showVideo);
        loadFromInternetBtn = view.findViewById(R.id.loadFromInternet);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mediaViewModel = new ViewModelProvider(this).get(MediaViewModel.class);
        playerViewModel = new ViewModelProvider(requireActivity()).get(PlayerViewModel.class);

        setupActions();
        observeAudio();
        return view;
    }

    private void setupActions() {
        playlistsBtn.setOnClickListener(v -> startActivity(new Intent(getContext(), PlaylistActivity.class)));
        showAudioBtn.setOnClickListener(v -> {
            currentFilter = "audio";
            observeAudio();
        });
        showVideoBtn.setOnClickListener(v -> {
            currentFilter = "video";
            observeVideo();
        });
        loadFromInternetBtn.setOnClickListener(v -> showInternetDialog());
    }

    private void observeAudio() {
        mediaViewModel.getAudioMedia().observe(getViewLifecycleOwner(), items -> {
            currentItems.clear();
            currentItems.addAll(items);
            bindMedia(items);
        });
    }

    private void observeVideo() {
        mediaViewModel.getVideoMedia().observe(getViewLifecycleOwner(), items -> {
            currentItems.clear();
            currentItems.addAll(items);
            bindMedia(items);
        });
    }

    private void bindMedia(List<MediaItemModel> items) {
        recyclerView.setAdapter(new MediaAdapter(items, this::openItem, this::showAddToPlaylistDialog));
    }

    private void openItem(MediaItemModel item) {
        if (item.isAudio()) {
            int startIndex = currentItems.indexOf(item);
            playerViewModel.setQueue(new ArrayList<>(currentItems), Math.max(startIndex, 0));
            IntentUtils.playAudio(requireContext(), item.uri);
        } else {
            Fragment fragment = new VideoPlayerFragment();
            Bundle args = new Bundle();
            args.putString("path", item.uri);
            fragment.setArguments(args);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    private void showInternetDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("https://example.com/file.mp3 or .mp4");

        new AlertDialog.Builder(requireContext())
                .setTitle("Load from internet")
                .setView(input)
                .setPositiveButton("Play", (dialog, which) -> {
                    String url = input.getText().toString().trim();
                    if (url.isEmpty()) return;
                    MediaItemModel item = mediaViewModel.buildRemoteItem(url, null);
                    if (item.isAudio()) {
                        List<MediaItemModel> queue = new ArrayList<>();
                        queue.add(item);
                        playerViewModel.setQueue(queue, 0);
                        IntentUtils.playAudio(requireContext(), item.uri);
                    } else {
                        Fragment fragment = new VideoPlayerFragment();
                        Bundle args = new Bundle();
                        args.putString("path", item.uri);
                        fragment.setArguments(args);
                        requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.container, fragment)
                                .addToBackStack(null)
                                .commit();
                    }
                })
                .setNeutralButton("Download", (dialog, which) -> {
                    String url = input.getText().toString().trim();
                    if (url.isEmpty()) return;
                    downloadFile(url);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadFile(String url) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, Uri.parse(url).getLastPathSegment());
        DownloadManager manager = (DownloadManager) requireContext().getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);
    }

    private void showAddToPlaylistDialog(MediaItemModel item) {
        if (!item.isAudio()) return;
        AddToPlaylistDialogFragment.newInstance(item.uri, item.name)
                .show(getChildFragmentManager(), "add_to_playlist");
    }
}
