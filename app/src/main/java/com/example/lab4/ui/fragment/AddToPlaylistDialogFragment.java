package com.example.lab4.ui.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.lab4.database.AppDatabase;
import com.example.lab4.persistence.Media;
import com.example.lab4.persistence.PlaylistMediaCrossRef;
import com.example.lab4.persistence.PlaylistWithMedia;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class AddToPlaylistDialogFragment extends DialogFragment {

    public static AddToPlaylistDialogFragment newInstance(String uri, String name) {
        Bundle args = new Bundle();
        args.putString("uri", uri);
        args.putString("name", name);
        AddToPlaylistDialogFragment fragment = new AddToPlaylistDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = requireActivity().getLayoutInflater().inflate(android.R.layout.list_content, null);
        ListView listView = view.findViewById(android.R.id.list);
        List<String> names = new ArrayList<>();
        List<PlaylistWithMedia> playlists = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, names);
        listView.setAdapter(adapter);

        Executors.newSingleThreadExecutor().execute(() -> {
            playlists.addAll(AppDatabase.getInstance(requireContext()).playlistDao().getPlaylists());
            for (PlaylistWithMedia item : playlists) {
                names.add(item.playlist.name);
            }
            requireActivity().runOnUiThread(adapter::notifyDataSetChanged);
        });

        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            PlaylistWithMedia selected = playlists.get(position);
            saveToPlaylist(selected.playlist.id);
        });

        return new AlertDialog.Builder(requireContext())
                .setTitle("Add to playlist")
                .setView(view)
                .setNegativeButton("Close", null)
                .create();
    }

    private void saveToPlaylist(int playlistId) {
        String uri = requireArguments().getString("uri");
        String name = requireArguments().getString("name");

        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            Media media = db.playlistDao().findMediaByUri(uri);
            int mediaId;
            if (media == null) {
                media = new Media();
                media.uri = uri;
                media.name = name;
                media.type = "audio";
                mediaId = (int) db.playlistDao().insertMedia(media);
            } else {
                mediaId = media.id;
            }

            PlaylistMediaCrossRef crossRef = new PlaylistMediaCrossRef();
            crossRef.playlistId = playlistId;
            crossRef.mediaId = mediaId;
            db.playlistDao().insertCrossRef(crossRef);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Added to playlist", Toast.LENGTH_SHORT).show();
                dismissAllowingStateLoss();
            });
        });
    }
}
