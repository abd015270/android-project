package com.example.studytaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {

    TextView txtAddTitle;
    EditText edtTaskTitle, edtSubject;
    Spinner spinnerPriority;
    RadioButton radioHomework, radioExam;
    CheckBox checkCompleted;
    Button btnSaveTask;

    TaskValidator validator;

    AppDatabase database;
    StudyTaskDao taskDao;

    boolean editMode = false;
    int editTaskId = 0;

    String[] priorities = {"High", "Medium", "Low"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        txtAddTitle = findViewById(R.id.txtAddTitle);
        edtTaskTitle = findViewById(R.id.edtTaskTitle);
        edtSubject = findViewById(R.id.edtSubject);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        radioHomework = findViewById(R.id.radioHomework);
        radioExam = findViewById(R.id.radioExam);
        checkCompleted = findViewById(R.id.checkCompleted);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        validator = new TaskValidator();

        database = AppDatabase.getInstance(this);
        taskDao = database.studyTaskDao();

        setupSpinner();
        readIntentData();

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void setupSpinner() {
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );

        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);
    }

    private void readIntentData() {
        Intent intent = getIntent();

        editMode = intent.getBooleanExtra("editMode", false);

        if (editMode) {
            editTaskId = intent.getIntExtra("taskId", 0);

            String title = intent.getStringExtra("taskTitle");
            String subject = intent.getStringExtra("taskSubject");
            String priority = intent.getStringExtra("taskPriority");
            String type = intent.getStringExtra("taskType");
            boolean completed = intent.getBooleanExtra("taskCompleted", false);

            txtAddTitle.setText("Edit Study Task");
            btnSaveTask.setText("Update Task");

            edtTaskTitle.setText(title);
            edtSubject.setText(subject);
            checkCompleted.setChecked(completed);

            if ("Exam".equals(type)) {
                radioExam.setChecked(true);
            } else {
                radioHomework.setChecked(true);
            }

            setPrioritySelection(priority);
        } else {
            txtAddTitle.setText("Add New Study Task");
            btnSaveTask.setText("Save Task");

            // Reading the values passed from MainActivity to satisfy Intent requirement
            String studentName = intent.getStringExtra("studentName");
            int screenNumber = intent.getIntExtra("screenNumber", 0);
        }
    }

    private void setPrioritySelection(String priority) {
        if (priority == null) {
            return;
        }

        for (int i = 0; i < priorities.length; i++) {
            if (priorities[i].equals(priority)) {
                spinnerPriority.setSelection(i);
                return;
            }
        }
    }

    private void saveTask() {
        String title = edtTaskTitle.getText().toString().trim();
        String subject = edtSubject.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        String type;

        if (radioHomework.isChecked()) {
            type = "Homework";
        } else if (radioExam.isChecked()) {
            type = "Exam";
        } else {
            type = "Practice";
        }

        boolean isCompleted = checkCompleted.isChecked();

        if (!validator.isValidText(title)) {
            Toast.makeText(this, validator.getErrorMessage("task title"), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validator.isValidText(subject)) {
            Toast.makeText(this, validator.getErrorMessage("subject name"), Toast.LENGTH_SHORT).show();
            return;
        }

        if (editMode) {
            updateExistingTask(title, subject, priority, type, isCompleted);
        } else {
            insertNewTask(title, subject, priority, type, isCompleted);
        }
    }

    private void insertNewTask(String title, String subject, String priority, String type, boolean isCompleted) {
        StudyTask task = new StudyTask(
                title,
                subject,
                priority,
                type,
                isCompleted
        );

        taskDao.insertTask(task);

        Toast.makeText(this, "Task saved successfully", Toast.LENGTH_SHORT).show();

        setResult(RESULT_OK);
        finish();
    }

    private void updateExistingTask(String title, String subject, String priority, String type, boolean isCompleted) {
        if (editTaskId == 0) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            return;
        }

        StudyTask task = new StudyTask(
                editTaskId,
                title,
                subject,
                priority,
                type,
                isCompleted
        );

        taskDao.updateTask(task);

        Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();

        setResult(RESULT_OK);
        finish();
    }
}