package com.photos.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Album implements Serializable {

    private static final long serialVersionUID = 1L;

    private String      name;
    private List<Photo> photos = new ArrayList<>();

    public Album(String name) {
        this.name = name;
    }

    public String      getName()       { return name;          }
    public List<Photo> getPhotos()     { return photos;        }
    public int         getPhotoCount() { return photos.size(); }

    public void setName(String name) { this.name = name; }

    public boolean addPhoto(Photo photo) {
        if (containsPhoto(photo.getFilePath())) return false;
        photos.add(photo);
        return true;
    }

    public boolean removePhoto(Photo photo) { return photos.remove(photo); }

    public boolean containsPhoto(String filePath) {
        return photos.stream().anyMatch(p -> p.getFilePath().equals(filePath));
    }

    @Override
    public String toString() { return name; }
}
