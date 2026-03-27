package com.example.lab4.ui;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.ui.model.MediaItemModel;

import java.util.List;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {

    public interface OnMediaClickListener {
        void onClick(MediaItemModel item);
    }

    private final List<MediaItemModel> list;
    private final OnMediaClickListener clickListener;
    private final OnMediaClickListener addListener;

    public MediaAdapter(List<MediaItemModel> list,
                        OnMediaClickListener clickListener,
                        OnMediaClickListener addListener) {
        this.list = list;
        this.clickListener = clickListener;
        this.addListener = addListener;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView artwork;
        TextView title;
        TextView subtitle;
        ImageButton addButton;

        public ViewHolder(@NonNull View view) {
            super(view);
            artwork = view.findViewById(R.id.itemArtwork);
            title = view.findViewById(R.id.itemTitle);
            subtitle = view.findViewById(R.id.itemSubtitle);
            addButton = view.findViewById(R.id.itemAction);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_media, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaItemModel item = list.get(position);
        holder.title.setText(item.name != null ? item.name : "Unknown title");

        if (item.isAudio()) {
            String artist = item.artist == null || item.artist.isBlank() ? "Unknown artist" : item.artist;
            String album = item.album == null || item.album.isBlank() ? "Unknown album" : item.album;
            holder.subtitle.setText(artist + " • " + album);
            holder.addButton.setVisibility(View.VISIBLE);
            holder.addButton.setOnClickListener(v -> addListener.onClick(item));

            if (item.artworkUri != null) {
                holder.artwork.setImageURI(Uri.parse(item.artworkUri));
                if (holder.artwork.getDrawable() == null) {
                    holder.artwork.setImageResource(R.drawable.ic_music_placeholder);
                }
            } else {
                holder.artwork.setImageResource(R.drawable.ic_music_placeholder);
            }
        } else {
            holder.subtitle.setText("Video");
            holder.addButton.setVisibility(View.GONE);
            holder.artwork.setImageResource(R.drawable.ic_video_placeholder);
        }

        holder.itemView.setOnClickListener(v -> clickListener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }
}
