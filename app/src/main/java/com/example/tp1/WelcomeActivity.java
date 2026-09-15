package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnGetStarted = findViewById(R.id.btnGetStarted);

        btnGetStarted.setOnClickListener(v -> {
            // TODO: check if there are existing tasks once TaskStore exists —
            // for now, always go to AddTaskActivity since the list starts empty
            Intent intent = new Intent(WelcomeActivity.this, AddTaskActivity.class);
            startActivity(intent);
            finish(); // removes Welcome from the back stack
        });
    }
}