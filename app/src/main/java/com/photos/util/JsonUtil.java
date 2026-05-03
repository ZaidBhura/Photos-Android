package com.photos.util;

import com.photos.model.Album;
import com.photos.model.DataManager;
import com.photos.model.Photo;
import com.photos.model.Tag;
import com.photos.model.TagType;
import com.photos.model.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class JsonUtil {

    public static JSONObject toJson(DataManager dm) throws JSONException {
        JSONObject root = new JSONObject();

        JSONArray tagTypesArr = new JSONArray();
        for (TagType tt : dm.getTagTypes()) {
            JSONObject obj = new JSONObject();
            obj.put("name", tt.getName());
            obj.put("allowMultiple", tt.isAllowMultipleValues());
            tagTypesArr.put(obj);
        }
        root.put("tagTypes", tagTypesArr);

        root.put("user", userToJson(dm.getUser()));
        return root;
    }

    private static JSONObject userToJson(User user) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("username", user.getUsername());
        JSONArray albumsArr = new JSONArray();
        for (Album a : user.getAlbums()) {
            albumsArr.put(albumToJson(a));
        }
        obj.put("albums", albumsArr);
        return obj;
    }

    private static JSONObject albumToJson(Album album) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("name", album.getName());
        JSONArray photosArr = new JSONArray();
        for (Photo p : album.getPhotos()) {
            photosArr.put(photoToJson(p));
        }
        obj.put("photos", photosArr);
        return obj;
    }

    private static JSONObject photoToJson(Photo photo) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("filePath", photo.getFilePath());
        JSONArray tagsArr = new JSONArray();
        for (Tag t : photo.getTags()) {
            JSONObject tagObj = new JSONObject();
            tagObj.put("name", t.getName());
            tagObj.put("value", t.getValue());
            tagsArr.put(tagObj);
        }
        obj.put("tags", tagsArr);
        return obj;
    }

    public static void fromJson(String json, DataManager dm) throws JSONException {
        JSONObject root = new JSONObject(json);

        List<TagType> tagTypes = dm.getTagTypes();
        tagTypes.clear();
        JSONArray tagTypesArr = root.getJSONArray("tagTypes");
        for (int i = 0; i < tagTypesArr.length(); i++) {
            JSONObject obj = tagTypesArr.getJSONObject(i);
            tagTypes.add(new TagType(obj.getString("name"), obj.getBoolean("allowMultiple")));
        }

        JSONObject userObj = root.getJSONObject("user");
        User user = dm.getUser();
        user.getAlbums().clear();

        JSONArray albumsArr = userObj.getJSONArray("albums");
        for (int i = 0; i < albumsArr.length(); i++) {
            JSONObject albumObj = albumsArr.getJSONObject(i);
            Album album = new Album(albumObj.getString("name"));

            JSONArray photosArr = albumObj.getJSONArray("photos");
            for (int j = 0; j < photosArr.length(); j++) {
                JSONObject photoObj = photosArr.getJSONObject(j);
                Photo photo = new Photo(photoObj.getString("filePath"));

                JSONArray tagsArr = photoObj.getJSONArray("tags");
                for (int k = 0; k < tagsArr.length(); k++) {
                    JSONObject tagObj = tagsArr.getJSONObject(k);
                    photo.addTag(new Tag(tagObj.getString("name"), tagObj.getString("value")));
                }
                album.addPhoto(photo);
            }
            user.addAlbum(album);
        }
    }
}
