package com.example.todoappp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity
        implements OnTaskDeleteListener, OnTaskCheckListener{
    RecyclerView recyclerView;
    TextView tvEmpty;
    FloatingActionButton fabAdd;
    ArrayList<Task> taskList;
    TaskAdapter adapter;
    SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "TodoPrefs";
    private static final String KEY_TASKS = "tasks";
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabAdd = findViewById(R.id.fabAdd);
        gson = new Gson();
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        taskList = loadTasks();
        adapter = new TaskAdapter(taskList, this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        updateEmptyState();
        fabAdd.setOnClickListener(v -> showAddTaskDialog());
    }
    private void showAddTaskDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_task, null);

        EditText etTask = dialogView.findViewById(R.id.etTask);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton(getString(R.string.save), null)
                .setNegativeButton(getString(R.string.cancel), null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String taskText = etTask.getText().toString().trim();

            if (taskText.isEmpty()) {
                etTask.setError(getString(R.string.enter_task));
            } else {
                addTask(taskText);
                dialog.dismiss();
            }
        });
    }
    private void addTask(String taskText) {
        Task newTask = new Task(taskText);
        taskList.add(0, newTask);
        adapter.notifyItemInserted(0);
        recyclerView.scrollToPosition(0);
        saveTasks();
        updateEmptyState();
        Toast.makeText(fabAdd.getContext(), getString(R.string.task_added), Toast.LENGTH_SHORT).show();

    }

    @Override
    public void onDelete(int position) {
        taskList.remove(position);
        adapter.notifyItemRemoved(position);
        saveTasks();
        updateEmptyState();
        Toast.makeText(this,  getString(R.string.task_deleted), Toast.LENGTH_SHORT).show();
    }
    @Override
    public void onCheck(int position, boolean isChecked) {
        taskList.get(position).setCompleted(isChecked);
        adapter.notifyItemChanged(position);
        saveTasks();
    }

    private void saveTasks() {
        String json = gson.toJson(taskList);
        sharedPreferences.edit().putString(KEY_TASKS, json).apply();
    }
    private ArrayList<Task> loadTasks() {
        String json = sharedPreferences.getString(KEY_TASKS, null);

        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Task>>() {
        }.getType();
        return gson.fromJson(json, type);
    }
    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

}