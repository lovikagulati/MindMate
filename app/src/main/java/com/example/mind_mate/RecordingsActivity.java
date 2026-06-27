package com.example.mind_mate;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class RecordingsActivity extends BaseActivity {

    private ListView listView;
    private ArrayList<String> recordingPaths;
    private ArrayList<String> displayNames;
    private ArrayAdapter<String> adapter;
    private MediaPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recordings);

        listView = findViewById(R.id.listView);
        recordingPaths = new ArrayList<>();
        displayNames = new ArrayList<>();

        loadRecordings();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayNames);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            playRecording(recordingPaths.get(position));
            Toast.makeText(this, "Playing: " + displayNames.get(position), Toast.LENGTH_SHORT).show();
        });

        setupCommonButtons();
    }

    private void loadRecordings() {
        File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (dir != null && dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    recordingPaths.add(file.getAbsolutePath());
                    displayNames.add(file.getName());
                }
            }
        }
    }

    private void playRecording(String path) {
        try {
            if (player != null) {
                player.release();
            }
            player = new MediaPlayer();
            player.setDataSource(path);
            player.prepare();
            player.start();
        } catch (IOException e) {
            Toast.makeText(this, "Playback failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
