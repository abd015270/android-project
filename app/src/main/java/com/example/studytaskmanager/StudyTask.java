package com.example.studytaskmanager;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "study_tasks")
public class StudyTask {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String subject;
    private String priority;
    private String type;
    private boolean completed;

    public StudyTask() {
    }

    @Ignore
    public StudyTask(String title, String subject, String priority, String type, boolean completed) {
        this.title = title;
        this.subject = subject;
        this.priority = priority;
        this.type = type;
        this.completed = completed;
    }

    @Ignore
    public StudyTask(int id, String title, String subject, String priority, String type, boolean completed) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.priority = priority;
        this.type = type;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }


    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }


    public String getStatusText() {
        if (completed) {
            return "Completed";
        } else {
            return "Not Completed";
        }
    }

    public String getDisplayText() {
        return title + " - " + subject + " - " + priority + " - " + getStatusText();
    }
}