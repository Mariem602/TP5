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

public class ListActivity extends AppCompatActivity {

    ArrayAdapter<String> adapter;
    ListView lvTasks;
    TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        lvTasks = findViewById(R.id.lvTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        Button btnAddTask = findViewById(R.id.btnAddTask);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, TaskStore.tasks);
        lvTasks.setAdapter(adapter);

        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(ListActivity.this, AddTaskActivity.class));
            // no finish() here — List stays on the back stack
        });

        // Tap a task to delete it (simple interaction for now)
        lvTasks.setOnItemClickListener((parent, view, position, id) -> {
            TaskStore.tasks.remove(position);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Task removed", Toast.LENGTH_SHORT).show();
            checkEmpty();
        });

        checkEmpty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged(); // picks up tasks added since we left
        checkEmpty();
    }

    private void checkEmpty() {
            tvEmptyState.setVisibility(TaskStore.tasks.isEmpty() ? View.VISIBLE : View.GONE);
        }
}