package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Main screen: shows all tasks in a list.
public class ListActivity extends AppCompatActivity {

    // Identifies WHICH startActivityForResult call an answer belongs to.
    private static final int REQ_CLEAR_DONE = 1;

    ArrayAdapter<Task> adapter; // bridge between the data (list) and the ListView
    ListView lvTasks;           // the scrolling list on screen
    TextView tvEmptyState;      // the "No tasks yet" message

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        lvTasks = findViewById(R.id.lvTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        Button btnAddTask = findViewById(R.id.btnAddTask);
        Button btnClearDone = findViewById(R.id.btnClearDone);

        // The adapter takes each Task in TaskStore.tasks, calls toString() on it,
        // and puts that text into a ready-made row layout
        // (android.R.layout.simple_list_item_1 = one line of text).
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, TaskStore.tasks);
        lvTasks.setAdapter(adapter);

        // "+ Add Task" button opens the add screen.
        // No finish() here, so List stays underneath and we come back to it.
        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(ListActivity.this, AddTaskActivity.class));
        });

        // "Clear Done": first check there is something to clear, then ask
        // ConfirmActivity "are you sure?" and wait for the Yes/No answer.
        btnClearDone.setOnClickListener(v -> {
            int doneCount = countDone();
            if (doneCount == 0) {
                Toast.makeText(this,
                        "No done tasks yet. Open a task and tick \"Mark as done\".",
                        Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(ListActivity.this, ConfirmActivity.class);
            intent.putExtra("message", "Remove " + doneCount + " completed task(s)?");
            startActivityForResult(intent, REQ_CLEAR_DONE);
        });

        // Runs when a row is tapped. "position" = index of the tapped row.
        lvTasks.setOnItemClickListener((parent, view, position, id) -> {
            Task task = TaskStore.tasks.get(position); // the tapped task

            // Pack the data to send into a Bundle (key -> value pairs).
            Bundle bundle = new Bundle();
            bundle.putString("taskName", task.getName());
            bundle.putInt("taskPosition", position);
            bundle.putBoolean("taskDone", task.isDone());

            // Put the Bundle in the Intent and open the detail screen.
            Intent intent = new Intent(ListActivity.this, TaskDetailActivity.class);
            intent.putExtra("taskBundle", bundle);
            startActivity(intent);
        });

        checkEmpty(); // show or hide the "No tasks yet" text at startup
    }

    // Receives the answer of the startActivityForResult call above.
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // "No" or Back gives RESULT_CANCELED -> nothing to do.
        if (resultCode != RESULT_OK) return;

        if (requestCode == REQ_CLEAR_DONE) {
            int removed = 0;
            // Loop backwards so removing an item doesn't shift the ones still to check.
            for (int i = TaskStore.tasks.size() - 1; i >= 0; i--) {
                if (TaskStore.tasks.get(i).isDone()) {
                    TaskStore.tasks.remove(i);
                    removed++;
                }
            }
            Toast.makeText(this, "Cleared " + removed + " task(s)", Toast.LENGTH_SHORT).show();
        }
        // No manual refresh: onResume() runs right after this and redraws the list.
    }

    // onResume runs every time this screen comes back to the front
    // (for example after adding, editing or deleting a task).
    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged(); // tells the list "data changed, redraw"
        checkEmpty();
    }

    // How many tasks are currently marked as done.
    private int countDone() {
        int count = 0;
        for (Task t : TaskStore.tasks) {
            if (t.isDone()) count++;
        }
        return count;
    }

    // Shows "No tasks yet" only when the list is empty.
    private void checkEmpty() {
        tvEmptyState.setVisibility(TaskStore.tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }
}