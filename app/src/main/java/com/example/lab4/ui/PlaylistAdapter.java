package com.example.lab4.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.R;
import com.example.lab4.persistence.PlaylistWithMedia;
import com.example.lab4.ui.activity.PlaylistDetailsActivity;

import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.ViewHolder> {

    private final List<PlaylistWithMedia> list;
    private final Context context;

    public PlaylistAdapter(List<PlaylistWithMedia> list, Context context) {
        this.list = list;
        this.context = context;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView subtitle;

        public ViewHolder(@NonNull View view) {
            super(view);
            title = view.findViewById(R.id.itemTitle);
            subtitle = view.findViewById(R.id.itemSubtitle);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlaylistWithMedia item = list.get(position);
        holder.title.setText(item.playlist.name);
        int count = item.mediaList == null ? 0 : item.mediaList.size();
        holder.subtitle.setText(count + " tracks");
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PlaylistDetailsActivity.class);
            intent.putExtra("playlistId", item.playlist.id);
            intent.putExtra("playlistName", item.playlist.name);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }
}
