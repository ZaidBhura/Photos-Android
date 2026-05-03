package com.photos.model;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Photo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String     filePath;
    private List<Tag>  tags = new ArrayList<>();

    public Photo(String filePath) {
        this.filePath = filePath;
    }

    public String    getFilePath() { return filePath; }
    public List<Tag> getTags()     { return tags;     }

    public boolean addTag(Tag tag) {
        if (tags.contains(tag)) return false;
        tags.add(tag);
        return true;
    }

    public boolean removeTag(Tag tag) { return tags.remove(tag); }

    public boolean hasTag(String name, String value) {
        return tags.contains(new Tag(name, value));
    }

    public boolean hasTagName(String name) {
        return tags.stream().anyMatch(t -> t.getName().equalsIgnoreCase(name));
    }

    public String getFileName() {
        return new File(filePath).getName();
    }

    @Override
    public String toString() {
        return getFileName();
    }
}
