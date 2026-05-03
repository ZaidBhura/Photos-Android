package com.photos.ui.album;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.photos.R;
import com.photos.model.Album;

import java.util.ArrayList;
import java.util.List;

public class AlbumListAdapter extends RecyclerView.Adapter<AlbumListAdapter.ViewHolder> {

    public interface OnAlbumClickListener {
        void onAlbumClick(Album album, int position);
    }

    private final List<Album>        albums   = new ArrayList<>();
    private       int                selected = -1;
    private final OnAlbumClickListener listener;

    public AlbumListAdapter(OnAlbumClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Album> newAlbums) {
        albums.clear();
        albums.addAll(newAlbums);
        selected = -1;
        notifyDataSetChanged();
    }

    public Album getSelectedAlbum() {
        return (selected >= 0 && selected < albums.size()) ? albums.get(selected) : null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Album album = albums.get(position);
        holder.tvName.setText(album.getName());
        holder.tvCount.setText(album.getPhotoCount() + " photo(s)");

        holder.itemView.setActivated(position == selected);
        holder.itemView.setBackgroundResource(
                position == selected ? R.color.selected_bg : android.R.color.transparent);

        holder.itemView.setOnClickListener(v -> {
            int old = selected;
            selected = holder.getAdapterPosition();
            if (old >= 0) notifyItemChanged(old);
            notifyItemChanged(selected);
            listener.onAlbumClick(album, selected);
        });
    }

    @Override
    public int getItemCount() { return albums.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCount;
        ViewHolder(View v) {
            super(v);
            tvName  = v.findViewById(R.id.tvAlbumName);
            tvCount = v.findViewById(R.id.tvPhotoCount);
        }
    }
}
