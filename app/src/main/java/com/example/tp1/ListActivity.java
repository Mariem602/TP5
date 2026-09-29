package com.example.tp1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

// Main screen: shows all tasks in a list.
public class ListActivity extends AppCompatActivity {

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

    // onResume runs every time this screen comes back to the front
    // (for example after adding, editing or deleting a task).
    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged(); // tells the list "data changed, redraw"
        checkEmpty();
    }

    // Shows "No tasks yet" only when the list is empty.
    private void checkEmpty() {
        tvEmptyState.setVisibility(TaskStore.tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }
}