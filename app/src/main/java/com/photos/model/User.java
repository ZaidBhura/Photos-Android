package com.photos.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String      username;
    private final List<Album> albums = new ArrayList<>();

    public User(String username) {
        this.username = username;
    }

    public String      getUsername() { return username; }
    public List<Album> getAlbums()   { return albums;   }

    public boolean addAlbum(Album album) {
        if (hasAlbum(album.getName())) return false;
        albums.add(album);
        return true;
    }

    public boolean removeAlbum(Album album) { return albums.remove(album); }

    public Album getAlbum(String name) {
        return albums.stream()
                .filter(a -> a.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public boolean hasAlbum(String name) { return getAlbum(name) != null; }

    @Override
    public String toString() { return username; }
}
