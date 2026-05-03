package com.photos.ui.search;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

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
import com.photos.ui.albumview.PhotoGridAdapter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class SearchFragment extends Fragment {

    private Spinner              spinnerType1, spinnerType2;
    private AutoCompleteTextView actvValue1, actvValue2;
    private RadioGroup           rgAndOr;
    private RecyclerView         rvResults;
    private TextView             tvResultsLabel;
    private View                 btnCreateAlbum;

    private PhotoGridAdapter resultsAdapter;
    private List<Photo>      currentResults;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        spinnerType1   = view.findViewById(R.id.spinnerType1);
        spinnerType2   = view.findViewById(R.id.spinnerType2);
        actvValue1     = view.findViewById(R.id.actvValue1);
        actvValue2     = view.findViewById(R.id.actvValue2);
        rgAndOr        = view.findViewById(R.id.rgAndOr);
        rvResults      = view.findViewById(R.id.rvResults);
        tvResultsLabel = view.findViewById(R.id.tvResultsLabel);
        btnCreateAlbum = view.findViewById(R.id.btnCreateAlbum);

        String[] tagTypes = {"person", "location"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, tagTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType1.setAdapter(typeAdapter);
        spinnerType2.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, tagTypes));
        ((ArrayAdapter<?>) spinnerType2.getAdapter())
                .setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerType1.setOnItemSelectedListener(buildAutocompleteListener(actvValue1));
        spinnerType2.setOnItemSelectedListener(buildAutocompleteListener(actvValue2));

        rvResults.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        resultsAdapter = new PhotoGridAdapter(null);
        rvResults.setAdapter(resultsAdapter);

        view.findViewById(R.id.btnSearch).setOnClickListener(v -> performSearch());
        btnCreateAlbum.setOnClickListener(v -> showCreateAlbumDialog());
        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                Navigation.findNavController(view).navigateUp());

        // populate initial autocomplete for tag 1
        populateAutocomplete(actvValue1, "person");
        populateAutocomplete(actvValue2, "person");
    }

    private AdapterView.OnItemSelectedListener buildAutocompleteListener(AutoCompleteTextView actv) {
        return new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                populateAutocomplete(actv, (String) parent.getItemAtPosition(pos));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
    }

    private void populateAutocomplete(AutoCompleteTextView actv, String typeName) {
        List<String> values = collectValuesForType(typeName);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, values);
        actv.setAdapter(adapter);
    }

    private List<String> collectValuesForType(String typeName) {
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (Album a : DataManager.getInstance().getUser().getAlbums()) {
            for (Photo p : a.getPhotos()) {
                for (com.photos.model.Tag t : p.getTags()) {
                    if (t.getName().equalsIgnoreCase(typeName)) {
                        seen.add(t.getValue());
                    }
                }
            }
        }
        return new ArrayList<>(seen);
    }

    private void performSearch() {
        String type1  = (String) spinnerType1.getSelectedItem();
        String value1 = actvValue1.getText().toString().trim();

        if (value1.isEmpty()) {
            showError("Enter at least a value for Tag 1.");
            return;
        }

        String type2  = (String) spinnerType2.getSelectedItem();
        String value2 = actvValue2.getText().toString().trim();
        boolean hasSecond = !value2.isEmpty();
        boolean isAnd = rgAndOr.getCheckedRadioButtonId() == R.id.radioAnd;

        List<Photo> all = allPhotosDeduped();
        List<Photo> results = new ArrayList<>();
        for (Photo p : all) {
            boolean m1 = p.hasTag(type1, value1);
            if (!hasSecond) {
                if (m1) results.add(p);
            } else {
                boolean m2 = p.hasTag(type2, value2);
                if (isAnd ? (m1 && m2) : (m1 || m2)) results.add(p);
            }
        }

        currentResults = results;
        resultsAdapter.updateData(results);
        tvResultsLabel.setVisibility(View.VISIBLE);
        tvResultsLabel.setText("Results: " + results.size() + " photo(s)");
        btnCreateAlbum.setEnabled(!results.isEmpty());
    }

    private List<Photo> allPhotosDeduped() {
        Map<String, Photo> seen = new LinkedHashMap<>();
        for (Album a : DataManager.getInstance().getUser().getAlbums()) {
            for (Photo p : a.getPhotos()) {
                seen.put(p.getFilePath(), p);
            }
        }
        return new ArrayList<>(seen.values());
    }

    private void showCreateAlbumDialog() {
        if (currentResults == null || currentResults.isEmpty()) return;

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_text, null);
        EditText input = dialogView.findViewById(R.id.editInput);
        input.setHint("Album name");

        new AlertDialog.Builder(requireContext())
                .setTitle("Save Results as Album")
                .setView(dialogView)
                .setPositiveButton("Create", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) { showError("Name cannot be empty."); return; }
                    User user = DataManager.getInstance().getUser();
                    if (user.hasAlbum(name)) {
                        showError("An album with that name already exists.");
                        return;
                    }
                    Album album = new Album(name);
                    for (Photo p : currentResults) {
                        album.addPhoto(p);
                    }
                    user.addAlbum(album);
                    DataManager.getInstance().save();
                    showInfo("Album \"" + name + "\" created with " + currentResults.size() + " photo(s).");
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

    private void showInfo(String msg) {
        new AlertDialog.Builder(requireContext())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }
}
