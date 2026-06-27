package com.example.mind_mate;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;

public class ThoughtsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thoughts);

        setupClickListeners();
        setupCommonButtons();
    }

    private void setupClickListeners() {
        findViewById(R.id.cardSad).setOnClickListener(v -> showThought("Sadness is like rain; it helps you grow. Take a moment to feel, then let it wash away. You are loved."));
        findViewById(R.id.cardAnxious).setOnClickListener(v -> showThought("Inhale peace, exhale worry. Your current situation is not your final destination. You are safe."));
        findViewById(R.id.cardAngry).setOnClickListener(v -> showThought("Anger is energy. Take a deep breath and channel it into something positive or peaceful. This too shall pass."));
        findViewById(R.id.cardStressed).setOnClickListener(v -> showThought("You don't have to carry the whole world. Do one small thing at a time. You've got this."));
        findViewById(R.id.cardLonely).setOnClickListener(v -> showThought("Being alone doesn't mean being lonely. It's a chance to reconnect with your own soul. You are your own best friend."));
        findViewById(R.id.cardOverwhelmed).setOnClickListener(v -> showThought("Stop. Breathe. Look at the sky. Break your tasks into tiny pieces. You don't have to do it all today."));
        findViewById(R.id.cardTired).setOnClickListener(v -> showThought("Rest is productive. Your body is asking for care. It's okay to do nothing for a while."));
        findViewById(R.id.cardConfused).setOnClickListener(v -> showThought("Clarity comes with time. Trust the process. Sometimes not knowing is the first step to a new discovery."));
        findViewById(R.id.cardUnmotivated).setOnClickListener(v -> showThought("One small step is better than no step. Start with something tiny. Inspiration will follow action."));
        findViewById(R.id.cardHappy).setOnClickListener(v -> showThought("Bask in this light! Share your joy, or keep it as a warm secret. You deserve this happiness."));
    }

    private void showThought(String thought) {
        if (scaleAnimation != null) {
            // We can't easily animate the dialog trigger, but we could animate the card if we passed the view
        }
        new AlertDialog.Builder(this)
                .setTitle("A Thought for You ✨")
                .setMessage(thought)
                .setPositiveButton("Thank you", null)
                .show();
    }
}
