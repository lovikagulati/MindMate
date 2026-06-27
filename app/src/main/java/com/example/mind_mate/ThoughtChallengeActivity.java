package com.example.mind_mate;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public class ThoughtChallengeActivity extends BaseActivity {

    private EditText etNegativeThought;
    private Button btnChallenge;
    private CardView cardResponse;
    private TextView tvChallengeResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thought_challenge);

        etNegativeThought = findViewById(R.id.etNegativeThought);
        btnChallenge = findViewById(R.id.btnChallenge);
        cardResponse = findViewById(R.id.cardResponse);
        tvChallengeResponse = findViewById(R.id.tvChallengeResponse);

        if (btnChallenge != null) {
            btnChallenge.setOnClickListener(v -> {
                if (scaleAnimation != null) v.startAnimation(scaleAnimation);
                String thought = etNegativeThought.getText().toString().trim();
                if (!TextUtils.isEmpty(thought)) {
                    challengeThought(thought);
                }
            });
        }
        
        setupCommonButtons();
    }

    private void challengeThought(String thought) {
        String response = "Is there actual proof for this thought? \n\n" +
                "What would you say to a dear friend who told you they felt this way? \n\n" +
                "Try to reframe it: 'I am doing my best, and that is enough.'";
        
        if (tvChallengeResponse != null) {
            tvChallengeResponse.setText(response);
        }
        if (cardResponse != null) {
            cardResponse.setVisibility(View.VISIBLE);
        }
    }
}
