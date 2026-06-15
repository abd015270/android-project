package com.example.studytaskmanager;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText edtSearch;
    Button btnAddTask, btnStatistics;
    ListView listTasks;
    TextView txtTasksCount, txtEmptyMessage;

    ArrayList<StudyTask> displayedTasks;
    ArrayList<String> taskLabels;

    ArrayAdapter<String> adapter;
    ActivityResultLauncher<Intent> addTaskLauncher;

    AppDatabase database;
    StudyTaskDao taskDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtSearch = findViewById(R.id.edtSearch);
        btnAddTask = findViewById(R.id.btnAddTask);
        btnStatistics = findViewById(R.id.btnStatistics);
        listTasks = findViewById(R.id.listTasks);
        txtTasksCount = findViewById(R.id.txtTasksCount);
        txtEmptyMessage = findViewById(R.id.txtEmptyMessage);

        database = AppDatabase.getInstance(this);
        taskDao = database.studyTaskDao();

        displayedTasks = new ArrayList<>();
        taskLabels = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                taskLabels
        );

        listTasks.setAdapter(adapter);

        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        loadTasks(edtSearch.getText().toString());
                    }
                }
        );

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);

            // Passing String value using Intent
            intent.putExtra("studentName", "Abdalhafez");

            // Passing numeric value using Intent
            intent.putExtra("screenNumber", 2);

            addTaskLauncher.launch(intent);
        });

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);

            // Passing String and number using Intent
            intent.putExtra("pageName", "Statistics Page");
            intent.putExtra("pageNumber", 4);

            startActivity(intent);
        });

        listTasks.setOnItemClickListener((parent, view, position, id) -> {
            StudyTask selectedTask = displayedTasks.get(position);

            Intent intent = new Intent(MainActivity.this, TaskDetailsActivity.class);

            intent.putExtra("taskId", selectedTask.getId());
            intent.putExtra("taskTitle", selectedTask.getTitle());
            intent.putExtra("taskSubject", selectedTask.getSubject());
            intent.putExtra("taskPriority", selectedTask.getPriority());
            intent.putExtra("taskType", selectedTask.getType());
            intent.putExtra("taskCompleted", selectedTask.isCompleted());

            startActivity(intent);
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadTasks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadTasks("");
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (taskDao != null && adapter != null) {
            loadTasks(edtSearch.getText().toString());
        }
    }

    private void loadTasks(String searchText) {
        displayedTasks.clear();
        taskLabels.clear();

        List<StudyTask> tasks;

        String query = searchText.trim();

        if (query.isEmpty()) {
            tasks = taskDao.getAllTasks();
        } else {
            tasks = taskDao.searchTasks("%" + query + "%");
        }

        displayedTasks.addAll(tasks);

        for (StudyTask task : displayedTasks) {
            taskLabels.add(task.getDisplayText());
        }

        txtTasksCount.setText("Tasks: " + displayedTasks.size());

        if (displayedTasks.isEmpty()) {
            txtEmptyMessage.setVisibility(View.VISIBLE);
            listTasks.setVisibility(View.GONE);
        } else {
            txtEmptyMessage.setVisibility(View.GONE);
            listTasks.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }
}