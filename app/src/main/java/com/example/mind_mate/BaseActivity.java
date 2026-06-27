package com.example.mind_mate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class BaseActivity extends AppCompatActivity {

    protected static final String PREFS_NAME = "MindMatePrefs";
    protected static final String KEY_ORIENTATION = "AppOrientation";
    protected Animation scaleAnimation;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        applyGlobalOrientation();
        super.onCreate(savedInstanceState);
        scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.scale);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyGlobalOrientation();
    }

    protected void applyGlobalOrientation() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int orientation = prefs.getInt(KEY_ORIENTATION, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        if (getRequestedOrientation() != orientation) {
            setRequestedOrientation(orientation);
        }
    }

    protected void toggleGlobalOrientation() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int current = prefs.getInt(KEY_ORIENTATION, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        int next = (current == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) 
                    ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT 
                    : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;

        prefs.edit().putInt(KEY_ORIENTATION, next).apply();
        setRequestedOrientation(next);
    }

    protected void setupCommonButtons() {
        Button btnRotate = findViewById(R.id.btnRotate);
        Button btnLogout = findViewById(R.id.btnLogout);

        if (btnRotate != null) {
            btnRotate.setOnClickListener(v -> {
                if (scaleAnimation != null) v.startAnimation(scaleAnimation);
                toggleGlobalOrientation();
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                if (scaleAnimation != null) v.startAnimation(scaleAnimation);
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}
