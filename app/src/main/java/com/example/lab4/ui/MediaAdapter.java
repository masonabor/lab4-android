package com.example.lab4.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.ui.model.MediaItemModel;

import java.util.List;
import java.util.function.Consumer;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {

    private List<MediaItemModel> list;
    private Consumer<MediaItemModel> listener;

    public MediaAdapter(List<MediaItemModel> list, Consumer<MediaItemModel> listener) {
        this.list = list;
        this.listener = listener;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;

        public ViewHolder(View view) {
            super(view);
            name = view.findViewById(android.R.id.text1);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        MediaItemModel item = list.get(position);

        holder.name.setText(item.name);

        holder.itemView.setOnClickListener(v -> listener.accept(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}