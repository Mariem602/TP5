package com.example.tp1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        EditText etTaskName = findViewById(R.id.etTaskName);
        Button btnSaveTask = findViewById(R.id.btnSaveTask);

        btnSaveTask.setOnClickListener(v -> {
            String task = etTaskName.getText().toString().trim();
            if (!task.isEmpty()) {
                TaskStore.tasks.add(task);
                finish(); // back to ListActivity
            }
        });
    }
}