package com.example.mind_mate;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MoodActivity extends BaseActivity {

    private Button btnHappy, btnOkay, btnSad;
    private TextView txtResult;
    private LinearLayout rootLayout;

    private SharedPreferences sp;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood);

        btnHappy = findViewById(R.id.btnHappy);
        btnOkay = findViewById(R.id.btnOkay);
        btnSad = findViewById(R.id.btnSad);
        txtResult = findViewById(R.id.txtResult);
        rootLayout = findViewById(R.id.moodRootLayout);

        sp = getSharedPreferences("MindMate", MODE_PRIVATE);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String savedMood = sp.getString("mood", getString(R.string.mood_default_result));
        txtResult.setText(getString(R.string.mood_last_saved, savedMood));

        btnHappy.setOnClickListener(v -> {
            saveMood(getString(R.string.mood_happy));
            changeThemeColor("#DFF9FB"); // Soft Sky Blue
        });
        btnOkay.setOnClickListener(v -> {
            saveMood(getString(R.string.mood_okay));
            changeThemeColor("#F7F9FC"); // Neutral Mist
        });
        btnSad.setOnClickListener(v -> {
            saveMood(getString(R.string.mood_sad));
            changeThemeColor("#E0C3FC"); // Soft Comforting Purple
        });
        
        setupCommonButtons();
    }

    private void changeThemeColor(String colorCode) {
        if (rootLayout != null) {
            rootLayout.setBackground(null); 
            rootLayout.setBackgroundColor(Color.parseColor(colorCode));
        }
    }

    private void saveMood(String mood) {
        SharedPreferences.Editor editor = sp.edit();
        editor.putString("mood", mood);
        editor.apply();

        txtResult.setText(getString(R.string.mood_saved_msg, mood));

        if (auth.getCurrentUser() != null) {
            String userId = auth.getCurrentUser().getUid();
            Map<String, Object> moodData = new HashMap<>();
            moodData.put("mood", mood);
            moodData.put("timestamp", com.google.firebase.Timestamp.now());

            db.collection("users").document(userId).collection("moods")
                    .add(moodData)
                    .addOnSuccessListener(ref -> Toast.makeText(this, "Synced with Cloud", Toast.LENGTH_SHORT).show());
        }
    }
}
