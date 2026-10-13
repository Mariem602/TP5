package com.example.tp1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

// Generic "Are you sure?" screen.
// Answers RESULT_OK on Yes, RESULT_CANCELED on No (or on Back).
public class ConfirmActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm);

        TextView tvMessage = findViewById(R.id.tvConfirmMessage);
        Button btnYes = findViewById(R.id.btnYes);
        Button btnNo = findViewById(R.id.btnNo);

        // The question to show is passed by the caller.
        tvMessage.setText(getIntent().getStringExtra("message"));

        btnYes.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });

        btnNo.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}