package com.example.studytaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StatisticsActivity extends AppCompatActivity {

    TextView txtStatsTitle, txtTotalTasks, txtCompletedTasks, txtNotCompletedTasks;
    TextView txtHighPriority, txtMediumPriority, txtLowPriority;
    TextView txtHomeworkTasks, txtExamTasks;
    Button btnBackFromStats;

    AppDatabase database;
    StudyTaskDao taskDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        txtStatsTitle = findViewById(R.id.txtStatsTitle);
        txtTotalTasks = findViewById(R.id.txtTotalTasks);
        txtCompletedTasks = findViewById(R.id.txtCompletedTasks);
        txtNotCompletedTasks = findViewById(R.id.txtNotCompletedTasks);
        txtHighPriority = findViewById(R.id.txtHighPriority);
        txtMediumPriority = findViewById(R.id.txtMediumPriority);
        txtLowPriority = findViewById(R.id.txtLowPriority);
        txtHomeworkTasks = findViewById(R.id.txtHomeworkTasks);
        txtExamTasks = findViewById(R.id.txtExamTasks);
        btnBackFromStats = findViewById(R.id.btnBackFromStats);

        database = AppDatabase.getInstance(this);
        taskDao = database.studyTaskDao();

        Intent intent = getIntent();
        String pageName = intent.getStringExtra("pageName");
        int pageNumber = intent.getIntExtra("pageNumber", 0);

        loadStatistics();

        btnBackFromStats.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        int total = taskDao.getTotalTasks();
        int completed = taskDao.getCompletedTasks();
        int notCompleted = taskDao.getNotCompletedTasks();

        int high = taskDao.getTasksByPriority("High");
        int medium = taskDao.getTasksByPriority("Medium");
        int low = taskDao.getTasksByPriority("Low");

        int homework = taskDao.getTasksByType("Homework");
        int exam = taskDao.getTasksByType("Exam");

        txtTotalTasks.setText("Total Tasks: " + total);
        txtCompletedTasks.setText("Completed Tasks: " + completed);
        txtNotCompletedTasks.setText("Not Completed Tasks: " + notCompleted);

        txtHighPriority.setText("High Priority: " + high);
        txtMediumPriority.setText("Medium Priority: " + medium);
        txtLowPriority.setText("Low Priority: " + low);

        txtHomeworkTasks.setText("Homework Tasks: " + homework);
        txtExamTasks.setText("Exam Tasks: " + exam);
    }
}