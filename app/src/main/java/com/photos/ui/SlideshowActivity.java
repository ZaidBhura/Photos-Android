package com.photos.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.photos.R;
import com.photos.model.Album;
import com.photos.model.DataManager;
import com.photos.model.Photo;
import com.photos.util.BitmapUtil;

import java.util.List;

public class SlideshowActivity extends AppCompatActivity {

    private List<Photo> photos;
    private int         index;

    private ImageView ivSlideshow;
    private TextView  tvFilename;
    private TextView  tvIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_slideshow);

        String albumName = getIntent().getStringExtra("albumName");
        int    startIdx  = getIntent().getIntExtra("startIndex", 0);

        Album album = DataManager.getInstance().getUser().getAlbum(albumName);
        if (album == null || album.getPhotos().isEmpty()) {
            finish();
            return;
        }

        photos = album.getPhotos();
        index  = Math.max(0, Math.min(startIdx, photos.size() - 1));

        ivSlideshow = findViewById(R.id.ivSlideshow);
        tvFilename  = findViewById(R.id.tvSlideshowFilename);
        tvIndex     = findViewById(R.id.tvIndex);

        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        btnPrev.setOnClickListener(v -> {
            index = (index - 1 + photos.size()) % photos.size();
            showPhoto();
        });
        btnNext.setOnClickListener(v -> {
            index = (index + 1) % photos.size();
            showPhoto();
        });

        showPhoto();
    }

    private void showPhoto() {
        Photo p = photos.get(index);
        BitmapUtil.loadFullSize(p.getFilePath(), ivSlideshow);
        tvFilename.setText(p.getFileName());
        tvIndex.setText((index + 1) + " / " + photos.size());
    }
}
