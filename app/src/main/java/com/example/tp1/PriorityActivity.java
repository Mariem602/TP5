package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

// A small picker screen: the user chooses Low / Normal / High and the
// choice is sent BACK to the caller with setResult().
public class PriorityActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_priority);

        TextView tvCurrent = findViewById(R.id.tvCurrentPriority);
        Button btnLow = findViewById(R.id.btnLow);
        Button btnNormal = findViewById(R.id.btnNormal);
        Button btnHigh = findViewById(R.id.btnHigh);

        // The caller tells us the current level so we can display it.
        int current = getIntent().getIntExtra("currentPriority", Task.NORMAL);
        String[] labels = {"Low", "Normal", "High"}; // index matches Task.LOW/NORMAL/HIGH
        tvCurrent.setText("Current priority: " + labels[current]);

        btnLow.setOnClickListener(v -> sendBack(Task.LOW));
        btnNormal.setOnClickListener(v -> sendBack(Task.NORMAL));
        btnHigh.setOnClickListener(v -> sendBack(Task.HIGH));
    }

    // Packs the chosen level into an Intent, returns it as RESULT_OK, and closes.
    // (Pressing Back instead gives RESULT_CANCELED automatically.)
    private void sendBack(int priority) {
        Intent result = new Intent();
        result.putExtra("priority", priority);
        setResult(RESULT_OK, result);
        finish();
    }
}