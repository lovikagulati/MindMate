package com.example.mind_mate;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;

public class WorryDelayActivity extends BaseActivity {

    private TextView tvTimer;
    private Button btnStartTimer;
    private CountDownTimer countDownTimer;
    private boolean timerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worry_delay);

        tvTimer = findViewById(R.id.tvWorryTimer);
        btnStartTimer = findViewById(R.id.btnStartWorryTimer);

        if (btnStartTimer != null) {
            btnStartTimer.setOnClickListener(v -> {
                if (scaleAnimation != null) v.startAnimation(scaleAnimation);
                if (!timerRunning) {
                    startWorryTimer();
                }
            });
        }

        setupCommonButtons();
    }

    private void startWorryTimer() {
        if (tvTimer != null) tvTimer.setVisibility(View.VISIBLE);
        if (btnStartTimer != null) {
            btnStartTimer.setEnabled(false);
            btnStartTimer.setAlpha(0.5f);
        }

        countDownTimer = new CountDownTimer(600000, 1000) { // 10 minutes
            @Override
            public void onTick(long millisUntilFinished) {
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                String timeLeft = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
                if (tvTimer != null) tvTimer.setText(timeLeft);
            }

            @Override
            public void onFinish() {
                if (tvTimer != null) tvTimer.setText("Time is up. How do you feel now?");
                if (btnStartTimer != null) {
                    btnStartTimer.setEnabled(true);
                    btnStartTimer.setAlpha(1.0f);
                }
                timerRunning = false;
            }
        }.start();

        timerRunning = true;
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }
}
