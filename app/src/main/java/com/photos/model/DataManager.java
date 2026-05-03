package com.photos.model;

import android.content.Context;

import com.photos.util.JsonUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private static DataManager instance;
    private static final String DATA_FILE = "photos_data.json";

    private final User         owner;
    private final List<TagType> tagTypes = new ArrayList<>();
    private       File          dataFile;

    private DataManager() {
        owner = new User("owner");
        tagTypes.add(new TagType("location", false));
        tagTypes.add(new TagType("person",   true));
    }

    public static DataManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DataManager not initialized — call init(Context) first");
        }
        return instance;
    }

    public static void init(Context context) {
        if (instance != null) return;
        instance = new DataManager();
        instance.dataFile = new File(context.getFilesDir(), DATA_FILE);
        instance.load();
    }

    public User         getUser()     { return owner;    }
    public List<TagType> getTagTypes() { return tagTypes; }

    public TagType getTagType(String name) {
        return tagTypes.stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public void save() {
        if (dataFile == null) return;
        try {
            JSONObject json = JsonUtil.toJson(this);
            try (FileWriter writer = new FileWriter(dataFile)) {
                writer.write(json.toString());
            }
        } catch (JSONException | IOException ignored) {}
    }

    private void load() {
        if (!dataFile.exists()) return;
        try {
            StringBuilder sb = new StringBuilder();
            try (FileReader reader = new FileReader(dataFile)) {
                char[] buf = new char[4096];
                int n;
                while ((n = reader.read(buf)) != -1) {
                    sb.append(buf, 0, n);
                }
            }
            JsonUtil.fromJson(sb.toString(), this);
        } catch (JSONException | IOException ignored) {}
    }
}
