package com.example.mind_mate;

import android.app.TimePickerDialog;
import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.Locale;

public class TimerActivity extends BaseActivity {

    private TextView timerText, treeView, fruit1, fruit2, fruit3;
    private Button btnStart, btnPause, btnReset, btnSetTime;

    private CountDownTimer timer;
    private long totalTime = 300000; // default 5 min
    private long timeLeft = 300000;
    private boolean isRunning = false;
    private MediaPlayer player;

    private final Handler nightHandler = new Handler();
    private boolean isNightMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        timerText = findViewById(R.id.timerText);
        treeView = findViewById(R.id.treeView);
        fruit1 = findViewById(R.id.fruit1);
        fruit2 = findViewById(R.id.fruit2);
        fruit3 = findViewById(R.id.fruit3);

        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPauseInner);
        btnReset = findViewById(R.id.btnReset);
        btnSetTime = findViewById(R.id.btnSetTime);

        updateTimerText();

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());
        btnSetTime.setOnClickListener(v -> showTimePicker());
        
        setupCommonButtons();
    }

    private void showTimePicker() {
        int minutes = (int) (timeLeft / 1000) / 60;
        int seconds = (int) (timeLeft / 1000) % 60;

        TimePickerDialog timePicker = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    totalTime = (hourOfDay * 60L + minute) * 1000;
                    timeLeft = totalTime;
                    resetFruits();
                    updateTimerText();
                }, minutes, seconds, true);
        timePicker.setTitle("Set Focus Duration");
        timePicker.show();
    }

    private void startTimer() {
        if (isRunning) return;
        
        nightHandler.removeCallbacksAndMessages(null);
        if (isNightMode) {
            resetFruits();
            isNightMode = false;
        }

        timer = new CountDownTimer(timeLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = millisUntilFinished;
                updateTimerText();
                updateFruitGrowth();
            }

            @Override
            public void onFinish() {
                timerText.setText("Golden Harvest! 🍊");
                isRunning = false;
                playAlarm();
                vibratePhone();
                showFinalFruits();
            }
        }.start();

        isRunning = true;
    }

    private void updateFruitGrowth() {
        double progress = (double) (totalTime - timeLeft) / totalTime;
        if (progress > 0.33) { fruit1.setVisibility(View.VISIBLE); fruit1.setText("🍊"); }
        if (progress > 0.66) { fruit2.setVisibility(View.VISIBLE); fruit2.setText("🍊"); }
        if (progress > 0.95) { fruit3.setVisibility(View.VISIBLE); fruit3.setText("🍊"); }
        treeView.setText("🌳");
    }

    private void showFinalFruits() {
        fruit1.setVisibility(View.VISIBLE);
        fruit2.setVisibility(View.VISIBLE);
        fruit3.setVisibility(View.VISIBLE);
        fruit1.setText("🍊"); fruit2.setText("🍊"); fruit3.setText("🍊");
        treeView.setText("🌳");
    }

    private void resetFruits() {
        fruit1.setVisibility(View.INVISIBLE);
        fruit2.setVisibility(View.INVISIBLE);
        fruit3.setVisibility(View.INVISIBLE);
        treeView.setText("🪴");
        timerText.setTextColor(getResources().getColor(R.color.primary));
    }

    private void pauseTimer() {
        if (timer != null) {
            timer.cancel();
            isRunning = false;
            
            // If paused for more than 5 seconds, switch to soothing Night Mode
            nightHandler.postDelayed(() -> {
                if (!isRunning) {
                    setToNightMode();
                }
            }, 5000); 
        }
    }

    private void setToNightMode() {
        isNightMode = true;
        if (fruit1.getVisibility() == View.VISIBLE) fruit1.setText("✨");
        if (fruit2.getVisibility() == View.VISIBLE) fruit2.setText("✨");
        if (fruit3.getVisibility() == View.VISIBLE) fruit3.setText("✨");
        treeView.setText("🌌"); 
        timerText.setText("Starlit...");
        timerText.setTextColor(getResources().getColor(R.color.text_secondary));
    }

    private void resetTimer() {
        if (timer != null) timer.cancel();
        nightHandler.removeCallbacksAndMessages(null);
        timeLeft = totalTime;
        isRunning = false;
        isNightMode = false;
        resetFruits();
        updateTimerText();
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeft / 1000) / 60;
        int seconds = (int) (timeLeft / 1000) % 60;
        String time = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        timerText.setText(time);
    }

    private void playAlarm() {
        try {
            Uri alarmSound = Settings.System.DEFAULT_NOTIFICATION_URI;
            if (player != null) player.release();
            player = MediaPlayer.create(this, alarmSound);
            if (player != null) player.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void vibratePhone() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) vibrator.vibrate(1000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) player.release();
        if (timer != null) timer.cancel();
        nightHandler.removeCallbacksAndMessages(null);
    }
}
