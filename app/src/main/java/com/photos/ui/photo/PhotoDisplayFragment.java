package com.photos.ui.photo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.photos.R;
import com.photos.model.Album;
import com.photos.model.DataManager;
import com.photos.model.Photo;
import com.photos.model.Tag;
import com.photos.model.TagType;
import com.photos.util.BitmapUtil;

import java.util.ArrayList;
import java.util.List;

public class PhotoDisplayFragment extends Fragment {

    private Photo       currentPhoto;
    private TagAdapter  tagAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_photo_display, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        String albumName = requireArguments().getString("albumName");
        String photoPath = requireArguments().getString("photoPath");

        Album album = DataManager.getInstance().getUser().getAlbum(albumName);
        if (album != null) {
            currentPhoto = album.getPhotos().stream()
                    .filter(p -> p.getFilePath().equals(photoPath))
                    .findFirst().orElse(null);
        }
        if (currentPhoto == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        ImageView ivPhoto = view.findViewById(R.id.ivPhoto);
        BitmapUtil.loadFullSize(currentPhoto.getFilePath(), ivPhoto);

        TextView tvFilename = view.findViewById(R.id.tvFilename);
        tvFilename.setText(currentPhoto.getFileName());

        RecyclerView rvTags = view.findViewById(R.id.rvTags);
        rvTags.setLayoutManager(new LinearLayoutManager(requireContext()));
        tagAdapter = new TagAdapter();
        rvTags.setAdapter(tagAdapter);
        refreshTags();

        view.findViewById(R.id.btnAddTag).setOnClickListener(v -> showAddTagDialog());
        view.findViewById(R.id.btnDeleteTag).setOnClickListener(v -> deleteSelectedTag());
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            DataManager.getInstance().save();
            Navigation.findNavController(view).navigateUp();
        });
    }

    private void refreshTags() {
        tagAdapter.updateData(currentPhoto.getTags());
    }

    private void showAddTagDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_tag, null);
        Spinner  spinner   = dialogView.findViewById(R.id.spinnerTagType);
        EditText editValue = dialogView.findViewById(R.id.editTagValue);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"person", "location"});
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Tag")
                .setView(dialogView)
                .setPositiveButton("Add", (d, w) -> {
                    String typeName = (String) spinner.getSelectedItem();
                    String value    = editValue.getText().toString().trim();
                    if (value.isEmpty()) {
                        showError("Value cannot be empty.");
                        return;
                    }
                    TagType type = DataManager.getInstance().getTagType(typeName);
                    if (type != null && !type.isAllowMultipleValues()
                            && currentPhoto.hasTagName(typeName)) {
                        showError("\"" + typeName + "\" only allows one value per photo.");
                        return;
                    }
                    Tag tag = new Tag(typeName, value);
                    if (!currentPhoto.addTag(tag)) {
                        showError("Tag already exists.");
                        return;
                    }
                    DataManager.getInstance().save();
                    refreshTags();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteSelectedTag() {
        Tag selected = tagAdapter.getSelectedTag();
        if (selected == null) { showError("Select a tag first."); return; }
        new AlertDialog.Builder(requireContext())
                .setMessage("Delete tag \"" + selected + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    currentPhoto.removeTag(selected);
                    DataManager.getInstance().save();
                    refreshTags();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showError(String msg) {
        new AlertDialog.Builder(requireContext())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    // Inner adapter for the tag list
    private static class TagAdapter extends RecyclerView.Adapter<TagAdapter.ViewHolder> {

        private final List<Tag> tags     = new ArrayList<>();
        private       int       selected = -1;

        void updateData(List<Tag> newTags) {
            tags.clear();
            tags.addAll(newTags);
            selected = -1;
            notifyDataSetChanged();
        }

        Tag getSelectedTag() {
            return (selected >= 0 && selected < tags.size()) ? tags.get(selected) : null;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_tag, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Tag tag = tags.get(position);
            holder.tvTag.setText(tag.toString());
            holder.itemView.setBackgroundResource(
                    position == selected ? R.color.selected_bg : android.R.color.transparent);
            holder.itemView.setOnClickListener(v -> {
                int old = selected;
                selected = holder.getAdapterPosition();
                if (old >= 0) notifyItemChanged(old);
                notifyItemChanged(selected);
            });
        }

        @Override
        public int getItemCount() { return tags.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTag;
            ViewHolder(View v) {
                super(v);
                tvTag = v.findViewById(R.id.tvTag);
            }
        }
    }
}
