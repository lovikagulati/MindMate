package com.example.mind_mate;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class MainActivity extends BaseActivity {

    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        requestPermissions(new String[]{
                android.Manifest.permission.RECORD_AUDIO
        }, 1);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        setupButtons();
        setupCommonButtons();
        checkNightMode();
    }

    private void setupButtons() {
        Button btnCalm = findViewById(R.id.btnCalm);
        Button btnMood = findViewById(R.id.btnMood);
        Button btnJournal = findViewById(R.id.btnJournal);
        Button btnTimer = findViewById(R.id.btnTimer);
        Button btnThoughts = findViewById(R.id.btnThoughts);
        Button btnSoothingSounds = findViewById(R.id.btnSoothingSounds);
        Button btnVentBox = findViewById(R.id.btnVentBox);
        Button btnThoughtChallenge = findViewById(R.id.btnThoughtChallenge);
        Button btnWorryDelay = findViewById(R.id.btnWorryDelay);

        if (btnCalm != null) btnCalm.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, CalmActivity.class)); });
        if (btnMood != null) btnMood.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, MoodActivity.class)); });
        if (btnJournal != null) btnJournal.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, JournalActivity.class)); });
        if (btnTimer != null) btnTimer.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, TimerActivity.class)); });
        if (btnThoughts != null) btnThoughts.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, ThoughtsActivity.class)); });
        if (btnVentBox != null) btnVentBox.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, VentActivity.class)); });
        if (btnThoughtChallenge != null) btnThoughtChallenge.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, ThoughtChallengeActivity.class)); });
        if (btnWorryDelay != null) btnWorryDelay.setOnClickListener(v -> { v.startAnimation(scaleAnimation); startActivity(new Intent(this, WorryDelayActivity.class)); });

        if (btnSoothingSounds != null) {
            btnSoothingSounds.setOnClickListener(v -> {
                v.startAnimation(scaleAnimation);
                toggleSoothingSounds();
            });
        }
    }

    private void toggleSoothingSounds() {
        if (isPlaying) {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }
            isPlaying = false;
            Toast.makeText(this, "Sounds Stopped", Toast.LENGTH_SHORT).show();
        } else {
            try {
                // The file in res/raw is actually named "rain.mp3"
                int resId = getResources().getIdentifier("rain", "raw", getPackageName());
                if (resId != 0) {
                    mediaPlayer = MediaPlayer.create(this, resId);
                    if (mediaPlayer != null) {
                        mediaPlayer.setLooping(true);
                        mediaPlayer.start();
                        isPlaying = true;
                        Toast.makeText(this, "Playing Soothing Rain...", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to initialize media player", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Audio file 'rain' not found in res/raw", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error playing sound: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void checkNightMode() {
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);

        if (hour >= 23 || hour < 6) {
            View mainLayout = findViewById(R.id.main);
            if (mainLayout != null) {
                mainLayout.setBackgroundColor(getResources().getColor(android.R.color.black));
            }
            TextView tvTitle = findViewById(R.id.tvTitle);
            if (tvTitle != null) {
                tvTitle.setText(R.string.night_mode_title);
                tvTitle.setTextColor(getResources().getColor(R.color.pastel_purple));
            }
            TextView tvSubtitle = findViewById(R.id.tvSubtitle);
            if (tvSubtitle != null) {
                tvSubtitle.setText(R.string.night_mode_desc);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
