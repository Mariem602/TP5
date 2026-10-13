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

    // Identify WHICH startActivityForResult call an answer belongs to.
    private static final int REQ_CONFIRM_DELETE = 1;
    private static final int REQ_PRIORITY = 2;

    // Fields (not local variables) so onActivityResult can use them.
    private TextView tvPriority;
    private int taskPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        TextView tvTaskName = findViewById(R.id.tvTaskName);
        TextView tvTaskPosition = findViewById(R.id.tvTaskPosition);
        tvPriority = findViewById(R.id.tvPriority);
        CheckBox cbDone = findViewById(R.id.cbDone);
        Button btnDelete = findViewById(R.id.btnDeleteTask);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnPriority = findViewById(R.id.btnPriority);

        // RECEIVING the data:
        // getIntent() = the Intent that started this screen.
        // getBundleExtra("taskBundle") = the Bundle attached under that key.
        // The key must match what ListActivity used in putExtra().
        Bundle bundle = getIntent().getBundleExtra("taskBundle");
        String name = bundle.getString("taskName");
        int position = bundle.getInt("taskPosition");
        boolean done = bundle.getBoolean("taskDone");
        taskPosition = position;

        // Display the received data.
        tvTaskName.setText(name);
        tvTaskPosition.setText("#" + (position + 1)); // +1 because indexes start at 0

        // NEW: show the task's current priority (read straight from the store).
        tvPriority.setText(TaskStore.tasks.get(position).getPriorityLabel());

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

        // NEW (#2): "Change priority" opens PriorityActivity and waits for the
        // chosen level to come back.
        btnPriority.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailActivity.this, PriorityActivity.class);
            intent.putExtra("currentPriority", TaskStore.tasks.get(position).getPriority());
            startActivityForResult(intent, REQ_PRIORITY);
        });

        // NEW (#3): Delete now asks "are you sure?" first (ConfirmActivity).
        // The real removal happens in onActivityResult, only if the answer is Yes.
        btnDelete.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailActivity.this, ConfirmActivity.class);
            intent.putExtra("message", "Delete this task?");
            startActivityForResult(intent, REQ_CONFIRM_DELETE);
        });

        // Back: just close this screen and reveal the list underneath.
        btnBack.setOnClickListener(v -> finish());
    }

    // Receives the answers from PriorityActivity and ConfirmActivity.
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Back / "No" -> RESULT_CANCELED -> nothing to do.
        if (resultCode != RESULT_OK) return;

        if (requestCode == REQ_PRIORITY && data != null) {
            int newPriority = data.getIntExtra("priority", Task.NORMAL);
            Task task = TaskStore.tasks.get(taskPosition);
            task.setPriority(newPriority);
            tvPriority.setText(task.getPriorityLabel()); // update the screen in place
        } else if (requestCode == REQ_CONFIRM_DELETE) {
            // Remove the task from the shared list, then close this screen.
            // ListActivity.onResume() will refresh the list.
            TaskStore.tasks.remove(taskPosition);
            Toast.makeText(this, "Task removed", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}