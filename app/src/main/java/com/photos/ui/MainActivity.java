package com.photos.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.photos.R;
import com.photos.model.DataManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DataManager.init(getApplicationContext());
        setContentView(R.layout.activity_main);
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.getInstance().save();
    }
}
