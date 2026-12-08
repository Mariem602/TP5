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

    // Request codes: they identify WHICH startActivityForResult call an answer belongs to.
    private static final int REQ_QUICK_ADD = 1;
    private static final int REQ_CLEAR_DONE = 2;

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
        Button btnQuickAdd = findViewById(R.id.btnQuickAdd);
        Button btnClearDone = findViewById(R.id.btnClearDone);
        Button btnServices = findViewById(R.id.btnServices);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, TaskStore.tasks);
        lvTasks.setAdapter(adapter);

        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(ListActivity.this, AddTaskActivity.class));
        });

        btnQuickAdd.setOnClickListener(v -> {
            startActivityForResult(new Intent(ListActivity.this, AddTaskActivity.class), REQ_QUICK_ADD);
        });

        btnClearDone.setOnClickListener(v -> {
            Intent intent = new Intent(ListActivity.this, ConfirmActivity.class);
            intent.putExtra("message", "Remove all completed tasks?");
            startActivityForResult(intent, REQ_CLEAR_DONE);
        });

        // NEW (services): opens the screen that launches the 3 started services.
        btnServices.setOnClickListener(v -> {
            startActivity(new Intent(ListActivity.this, ServicesActivity.class));
        });

        lvTasks.setOnItemClickListener((parent, view, position, id) -> {
            Task task = TaskStore.tasks.get(position);

            Bundle bundle = new Bundle();
            bundle.putString("taskName", task.getName());
            bundle.putInt("taskPosition", position);
            bundle.putBoolean("taskDone", task.isDone());

            Intent intent = new Intent(ListActivity.this, TaskDetailActivity.class);
            intent.putExtra("taskBundle", bundle);
            startActivity(intent);
        });

        checkEmpty();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) return;

        if (requestCode == REQ_QUICK_ADD && data != null) {
            Toast.makeText(this, "Added: " + data.getStringExtra("addedName"),
                    Toast.LENGTH_SHORT).show();
        } else if (requestCode == REQ_CLEAR_DONE) {
            for (int i = TaskStore.tasks.size() - 1; i >= 0; i--) {
                if (TaskStore.tasks.get(i).isDone()) {
                    TaskStore.tasks.remove(i);
                }
            }
            Toast.makeText(this, "Done tasks cleared", Toast.LENGTH_SHORT).show();
        }
    }

    // onResume also refreshes the list after RetourReceiver added "Idee : ..." tasks.
    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
        checkEmpty();
    }

    private void checkEmpty() {
        tvEmptyState.setVisibility(TaskStore.tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }
}