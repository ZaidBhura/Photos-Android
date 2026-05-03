package com.photos.ui.albumview;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.photos.R;
import com.photos.model.Photo;
import com.photos.util.BitmapUtil;

import java.util.ArrayList;
import java.util.List;

public class PhotoGridAdapter extends RecyclerView.Adapter<PhotoGridAdapter.ViewHolder> {

    public interface OnPhotoClickListener {
        void onPhotoClick(Photo photo, int position);
    }

    private final List<Photo>         photos   = new ArrayList<>();
    private       int                 selected = -1;
    private final OnPhotoClickListener listener;

    private static final int THUMB_PX = 300;

    public PhotoGridAdapter(OnPhotoClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Photo> newPhotos) {
        photos.clear();
        photos.addAll(newPhotos);
        selected = -1;
        notifyDataSetChanged();
    }

    public Photo getSelectedPhoto() {
        return (selected >= 0 && selected < photos.size()) ? photos.get(selected) : null;
    }

    public int getSelectedPosition() { return selected; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_photo_thumb, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Photo photo = photos.get(position);
        holder.tvFilename.setText(photo.getFileName());
        holder.ivThumb.setImageBitmap(null);
        BitmapUtil.loadThumbnail(photo.getFilePath(), THUMB_PX, holder.ivThumb);

        holder.itemView.setBackgroundResource(
                position == selected ? R.drawable.selected_border : R.drawable.unselected_border);

        holder.itemView.setOnClickListener(v -> {
            int old = selected;
            selected = holder.getAdapterPosition();
            if (old >= 0) notifyItemChanged(old);
            notifyItemChanged(selected);
            if (listener != null) listener.onPhotoClick(photo, selected);
        });
    }

    @Override
    public int getItemCount() { return photos.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView  tvFilename;
        ViewHolder(View v) {
            super(v);
            ivThumb    = v.findViewById(R.id.ivThumb);
            tvFilename = v.findViewById(R.id.tvFilename);
        }
    }
}
