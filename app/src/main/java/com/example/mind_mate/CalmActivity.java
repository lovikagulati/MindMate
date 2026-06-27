package com.example.mind_mate;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

public class CalmActivity extends BaseActivity {

    private TextView breathText;
    private Button startBtn, stopBtn;
    private View circle;
    private Animation zoom;

    private int i = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable breathingRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calm);

        breathText = findViewById(R.id.breathText);
        startBtn = findViewById(R.id.startBtn);
        stopBtn = findViewById(R.id.stopBtn);
        circle = findViewById(R.id.breathCircle);

        zoom = AnimationUtils.loadAnimation(this, R.anim.zoom);

        if (startBtn != null) {
            startBtn.setOnClickListener(v -> {
                v.startAnimation(scaleAnimation);
                startBreathing();
            });
        }
        if (stopBtn != null) {
            stopBtn.setOnClickListener(v -> {
                v.startAnimation(scaleAnimation);
                stopBreathing();
            });
        }

        setupCommonButtons();

        breathingRunnable = new Runnable() {
            @Override
            public void run() {
                if (breathText != null) {
                    int[] stepResources = {R.string.breath_in, R.string.breath_hold, R.string.breath_out};
                    breathText.setText(stepResources[i % 3]);
                    i++;

                    if (i < 9) {
                        handler.postDelayed(this, 2000);
                    } else {
                        finishBreathing();
                    }
                }
            }
        };
    }

    private void startBreathing() {
        i = 0;
        startBtn.setVisibility(View.GONE);
        stopBtn.setVisibility(View.VISIBLE);

        if (circle != null) {
            circle.startAnimation(zoom);
        }

        handler.post(breathingRunnable);
    }

    private void stopBreathing() {
        handler.removeCallbacks(breathingRunnable);
        if (circle != null) {
            circle.clearAnimation();
        }
        i = 0;
        if (breathText != null) {
            breathText.setText(R.string.breath_press_start);
        }
        startBtn.setVisibility(View.VISIBLE);
        stopBtn.setVisibility(View.GONE);
    }

    private void finishBreathing() {
        if (breathText != null) {
            breathText.setText(R.string.calm_done);
        }
        i = 0;
        startBtn.setVisibility(View.VISIBLE);
        stopBtn.setVisibility(View.GONE);
        if (circle != null) {
            circle.clearAnimation();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopBreathing();
    }
}
