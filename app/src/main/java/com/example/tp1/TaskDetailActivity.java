package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Shows one task's details. Receives its data from ListActivity via a Bundle.
public class TaskDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        TextView tvTaskName = findViewById(R.id.tvTaskName);
        TextView tvTaskPosition = findViewById(R.id.tvTaskPosition);
        CheckBox cbDone = findViewById(R.id.cbDone);
        Button btnDelete = findViewById(R.id.btnDeleteTask);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnEdit = findViewById(R.id.btnEdit);

        // RECEIVING the data:
        // getIntent() = the Intent that started this screen.
        // getBundleExtra("taskBundle") = the Bundle attached under that key.
        // The key must match what ListActivity used in putExtra().
        Bundle bundle = getIntent().getBundleExtra("taskBundle");
        String name = bundle.getString("taskName");
        int position = bundle.getInt("taskPosition");
        boolean done = bundle.getBoolean("taskDone");

        // Display the received data.
        tvTaskName.setText(name);
        tvTaskPosition.setText("#" + (position + 1)); // +1 because indexes start at 0

        // Set the checkbox to the task's current state (without triggering the listener below).
        cbDone.setChecked(done);

        // Runs each time the box is ticked or unticked. The change is written
        // to the REAL task in TaskStore (the Bundle only carried a copy).
        cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            TaskStore.tasks.get(position).setDone(isChecked);
        });

        // Edit: send name + position to EditTaskActivity in a new Bundle.
        btnEdit.setOnClickListener(v -> {
            Bundle editBundle = new Bundle();
            editBundle.putString("taskName", name);
            editBundle.putInt("taskPosition", position);

            Intent intent = new Intent(TaskDetailActivity.this, EditTaskActivity.class);
            intent.putExtra("editBundle", editBundle);
            startActivity(intent);
        });

        // Delete: remove the task from the shared list, then close this screen.
        // ListActivity.onResume() will refresh the list.
        btnDelete.setOnClickListener(v -> {
            TaskStore.tasks.remove(position);
            Toast.makeText(this, "Task removed", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Back: just close this screen and reveal the list underneath.
        btnBack.setOnClickListener(v -> finish());
    }
}