package com.photos.ui.albumview;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.photos.R;
import com.photos.model.Album;
import com.photos.model.DataManager;
import com.photos.model.Photo;
import com.photos.model.User;
import com.photos.ui.SlideshowActivity;
import com.photos.util.BitmapUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class AlbumViewFragment extends Fragment {

    private Album            currentAlbum;
    private PhotoGridAdapter adapter;
    private ActivityResultLauncher<String[]> pickPhoto;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pickPhoto = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri == null) return;
                    try {
                        requireContext().getContentResolver()
                                .takePersistableUriPermission(uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {}

                    Executors.newSingleThreadExecutor().execute(() -> {
                        String path = BitmapUtil.copyToAppStorage(requireContext(), uri);
                        if (path == null) {
                            requireView().post(() -> showError("Could not load image."));
                            return;
                        }
                        Photo photo = findOrCreatePhoto(path);
                        if (!currentAlbum.addPhoto(photo)) {
                            requireView().post(() -> showError("Photo already in this album."));
                            return;
                        }
                        DataManager.getInstance().save();
                        requireView().post(() -> adapter.updateData(currentAlbum.getPhotos()));
                    });
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_album_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        String albumName = requireArguments().getString("albumName");
        currentAlbum = DataManager.getInstance().getUser().getAlbum(albumName);

        TextView tvTitle = view.findViewById(R.id.tvAlbumTitle);
        tvTitle.setText(albumName);

        RecyclerView rv = view.findViewById(R.id.rvPhotos);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        adapter = new PhotoGridAdapter((photo, pos) -> {});
        rv.setAdapter(adapter);
        adapter.updateData(currentAlbum.getPhotos());

        view.findViewById(R.id.btnAdd).setOnClickListener(v ->
                pickPhoto.launch(new String[]{"image/*"}));
        view.findViewById(R.id.btnRemove).setOnClickListener(v -> removeSelected());
        view.findViewById(R.id.btnView).setOnClickListener(v -> viewSelected(view));
        view.findViewById(R.id.btnMove).setOnClickListener(v -> showMoveDialog());
        view.findViewById(R.id.btnSlideshow).setOnClickListener(v -> launchSlideshow());
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            DataManager.getInstance().save();
            Navigation.findNavController(view).navigateUp();
        });
    }

    private void removeSelected() {
        Photo p = adapter.getSelectedPhoto();
        if (p == null) { showError("Select a photo first."); return; }
        new AlertDialog.Builder(requireContext())
                .setMessage("Remove this photo from the album?")
                .setPositiveButton("Remove", (d, w) -> {
                    currentAlbum.removePhoto(p);
                    DataManager.getInstance().save();
                    adapter.updateData(currentAlbum.getPhotos());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void viewSelected(View root) {
        Photo p = adapter.getSelectedPhoto();
        if (p == null) { showError("Select a photo first."); return; }
        Bundle args = new Bundle();
        args.putString("albumName", currentAlbum.getName());
        args.putString("photoPath", p.getFilePath());
        Navigation.findNavController(root).navigate(R.id.action_albumView_to_photoDisplay, args);
    }

    private void showMoveDialog() {
        Photo p = adapter.getSelectedPhoto();
        if (p == null) { showError("Select a photo first."); return; }

        User user = DataManager.getInstance().getUser();
        List<String> otherNames = new ArrayList<>();
        for (Album a : user.getAlbums()) {
            if (!a.getName().equals(currentAlbum.getName())) {
                otherNames.add(a.getName());
            }
        }
        if (otherNames.isEmpty()) { showError("No other albums to move to."); return; }

        String[] items = otherNames.toArray(new String[0]);
        final int[] chosen = {0};

        new AlertDialog.Builder(requireContext())
                .setTitle("Move to Album")
                .setSingleChoiceItems(items, 0, (d, which) -> chosen[0] = which)
                .setPositiveButton("Move", (d, w) -> {
                    Album dest = user.getAlbum(items[chosen[0]]);
                    if (dest == null) return;
                    if (!dest.addPhoto(p)) {
                        showError("Photo already exists in that album.");
                        return;
                    }
                    currentAlbum.removePhoto(p);
                    DataManager.getInstance().save();
                    adapter.updateData(currentAlbum.getPhotos());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void launchSlideshow() {
        if (currentAlbum.getPhotos().isEmpty()) {
            showError("No photos in album.");
            return;
        }
        int startIdx = adapter.getSelectedPosition();
        if (startIdx < 0) startIdx = 0;
        Intent intent = new Intent(requireContext(), SlideshowActivity.class);
        intent.putExtra("albumName", currentAlbum.getName());
        intent.putExtra("startIndex", startIdx);
        startActivity(intent);
    }

    private Photo findOrCreatePhoto(String path) {
        for (Album a : DataManager.getInstance().getUser().getAlbums()) {
            for (Photo p : a.getPhotos()) {
                if (p.getFilePath().equals(path)) return p;
            }
        }
        return new Photo(path);
    }

    private void showError(String msg) {
        new AlertDialog.Builder(requireContext())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }
}
