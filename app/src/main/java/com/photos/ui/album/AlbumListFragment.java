package com.photos.ui.album;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.photos.R;
import com.photos.model.Album;
import com.photos.model.DataManager;
import com.photos.model.User;

public class AlbumListFragment extends Fragment {

    private AlbumListAdapter adapter;
    private User             user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_album_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        user = DataManager.getInstance().getUser();

        RecyclerView rv = view.findViewById(R.id.rvAlbums);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        adapter = new AlbumListAdapter((album, pos) -> {});
        rv.setAdapter(adapter);

        view.findViewById(R.id.btnCreate).setOnClickListener(v -> showCreateDialog(view));
        view.findViewById(R.id.btnRename).setOnClickListener(v -> showRenameDialog(view));
        view.findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete(view));
        view.findViewById(R.id.btnOpen).setOnClickListener(v -> openSelected(view));
        view.findViewById(R.id.btnSearch).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_albumList_to_search));
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        adapter.updateData(user.getAlbums());
    }

    private void showCreateDialog(View root) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_text, null);
        EditText input = dialogView.findViewById(R.id.editInput);
        input.setHint("Album name");

        new AlertDialog.Builder(requireContext())
                .setTitle("New Album")
                .setView(dialogView)
                .setPositiveButton("Create", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        showError("Name cannot be empty.");
                        return;
                    }
                    if (user.hasAlbum(name)) {
                        showError("An album with that name already exists.");
                        return;
                    }
                    user.addAlbum(new Album(name));
                    DataManager.getInstance().save();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRenameDialog(View root) {
        Album selected = adapter.getSelectedAlbum();
        if (selected == null) { showError("Select an album first."); return; }

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_text, null);
        EditText input = dialogView.findViewById(R.id.editInput);
        input.setText(selected.getName());
        input.setHint("New name");

        new AlertDialog.Builder(requireContext())
                .setTitle("Rename Album")
                .setView(dialogView)
                .setPositiveButton("Rename", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) { showError("Name cannot be empty."); return; }
                    if (!name.equalsIgnoreCase(selected.getName()) && user.hasAlbum(name)) {
                        showError("An album with that name already exists.");
                        return;
                    }
                    selected.setName(name);
                    DataManager.getInstance().save();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(View root) {
        Album selected = adapter.getSelectedAlbum();
        if (selected == null) { showError("Select an album first."); return; }

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Album")
                .setMessage("Delete \"" + selected.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    user.removeAlbum(selected);
                    DataManager.getInstance().save();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openSelected(View root) {
        Album selected = adapter.getSelectedAlbum();
        if (selected == null) { showError("Select an album first."); return; }

        Bundle args = new Bundle();
        args.putString("albumName", selected.getName());
        Navigation.findNavController(root).navigate(R.id.action_albumList_to_albumView, args);
    }

    private void showError(String msg) {
        new AlertDialog.Builder(requireContext())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }
}
