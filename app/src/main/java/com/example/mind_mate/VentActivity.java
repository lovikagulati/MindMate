package com.example.mind_mate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

public class VentActivity extends BaseActivity {

    private EditText etVent;
    private Button btnCloseVent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vent);

        etVent = findViewById(R.id.etVent);
        btnCloseVent = findViewById(R.id.btnCloseVent);

        if (btnCloseVent != null) {
            btnCloseVent.setOnClickListener(v -> {
                if (etVent != null) {
                    etVent.setText("");
                }
                finish();
            });
        }
        
        setupCommonButtons();
    }

    @Override
    protected void onDestroy() {
        if (etVent != null) {
            etVent.setText("");
        }
        super.onDestroy();
    }
}
