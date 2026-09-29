package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

// The first screen (the LAUNCHER activity declared in the manifest).
public class WelcomeActivity extends AppCompatActivity {

    // onCreate runs once when the screen is created.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // required: lets Android do its setup

        // Loads activity_main.xml and builds the real View objects from it.
        setContentView(R.layout.activity_main);

        // Finds the button object inside the layout, using its id from the XML.
        // Must come AFTER setContentView, otherwise the views don't exist yet.
        Button btnGetStarted = findViewById(R.id.btnGetStarted);

        // Runs the code inside ONLY when the button is tapped.
        btnGetStarted.setOnClickListener(v -> {
            // Intent = a request to Android: "open AddTaskActivity, coming from here".
            Intent intent = new Intent(WelcomeActivity.this, AddTaskActivity.class);
            startActivity(intent);
            finish(); // closes Welcome so Back doesn't return to it
        });
    }
}