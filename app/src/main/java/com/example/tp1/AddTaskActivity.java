package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

// Screen where the user types a new task and saves it.
public class AddTaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task); // show activity_add_task.xml

        // Connect Java variables to the views defined in the XML.
        EditText etTaskName = findViewById(R.id.etTaskName);
        Button btnSaveTask = findViewById(R.id.btnSaveTask);

        btnSaveTask.setOnClickListener(v -> {
            // Read what the user typed; trim() removes spaces at both ends.
            String task = etTaskName.getText().toString().trim();

            // Only save if something was actually typed.
            if (!task.isEmpty()) {
                // Create a Task object and add it to the shared list.
                TaskStore.tasks.add(new Task(task));

                // Go to the list. CLEAR_TOP: if a ListActivity is already on the
                // back stack, go back to it and close everything above it, instead
                // of creating a second one. SINGLE_TOP: reuse it instead of
                // recreating it.
                Intent intent = new Intent(AddTaskActivity.this, ListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish(); // close this screen
            }
        });
    }
}