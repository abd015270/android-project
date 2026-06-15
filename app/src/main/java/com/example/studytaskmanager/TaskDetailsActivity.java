package com.example.studytaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class TaskDetailsActivity extends AppCompatActivity {

    TextView txtTaskId, txtTaskTitle, txtTaskSubject, txtTaskPriority, txtTaskType, txtTaskCompleted;
    Button btnBackHome, btnDeleteTask, btnEditTask;

    AppDatabase database;
    StudyTaskDao taskDao;

    int taskId;
    StudyTask currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        txtTaskId = findViewById(R.id.txtTaskId);
        txtTaskTitle = findViewById(R.id.txtTaskTitle);
        txtTaskSubject = findViewById(R.id.txtTaskSubject);
        txtTaskPriority = findViewById(R.id.txtTaskPriority);
        txtTaskType = findViewById(R.id.txtTaskType);
        txtTaskCompleted = findViewById(R.id.txtTaskCompleted);

        btnBackHome = findViewById(R.id.btnBackHome);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);
        btnEditTask = findViewById(R.id.btnEditTask);

        database = AppDatabase.getInstance(this);
        taskDao = database.studyTaskDao();

        taskId = getIntent().getIntExtra("taskId", 0);

        loadTaskDetails();

        btnBackHome.setOnClickListener(v -> finish());

        btnDeleteTask.setOnClickListener(v -> showDeleteConfirmation());

        btnEditTask.setOnClickListener(v -> {
            if (currentTask == null) {
                Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(TaskDetailsActivity.this, AddTaskActivity.class);

            intent.putExtra("editMode", true);
            intent.putExtra("taskId", currentTask.getId());
            intent.putExtra("taskTitle", currentTask.getTitle());
            intent.putExtra("taskSubject", currentTask.getSubject());
            intent.putExtra("taskPriority", currentTask.getPriority());
            intent.putExtra("taskType", currentTask.getType());
            intent.putExtra("taskCompleted", currentTask.isCompleted());

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTaskDetails();
    }

    private void loadTaskDetails() {
        if (taskId == 0) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentTask = taskDao.getTaskById(taskId);

        if (currentTask == null) {
            Toast.makeText(this, "Task was deleted", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTaskId.setText("Task ID: " + currentTask.getId());
        txtTaskTitle.setText("Title: " + currentTask.getTitle());
        txtTaskSubject.setText("Subject: " + currentTask.getSubject());
        txtTaskPriority.setText("Priority: " + currentTask.getPriority());
        txtTaskType.setText("Type: " + currentTask.getType());
        txtTaskCompleted.setText("Completed: " + (currentTask.isCompleted() ? "Yes" : "No"));
    }

    private void showDeleteConfirmation() {
        if (currentTask == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    taskDao.deleteTaskById(currentTask.getId());
                    Toast.makeText(this, "Task deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}