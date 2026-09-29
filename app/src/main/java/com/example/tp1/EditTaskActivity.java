package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Lets the user rename a task. Receives the task's data via a Bundle.
public class EditTaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        EditText etEditName = findViewById(R.id.etEditName);
        Button btnCancel = findViewById(R.id.btnCancelEdit);
        Button btnSave = findViewById(R.id.btnSaveEdit);

        // Receive the Bundle sent by TaskDetailActivity ("editBundle" key must match).
        Bundle bundle = getIntent().getBundleExtra("editBundle");
        String oldName = bundle.getString("taskName");
        int position = bundle.getInt("taskPosition");

        // Pre-fill the text box with the current name and put the cursor at the end.
        etEditName.setText(oldName);
        etEditName.setSelection(oldName.length());

        // Cancel: close without changing anything.
        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String newName = etEditName.getText().toString().trim();

            // Refuse an empty name: show a message and stop (return exits the lambda).
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name can't be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update the REAL task using the position we received.
            TaskStore.tasks.get(position).setName(newName);

            // Return to the list. CLEAR_TOP also closes the detail screen,
            // which would otherwise still show the old name.
            Intent intent = new Intent(EditTaskActivity.this, ListActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}