package com.example.studytaskmanager;

public class TaskValidator {

    public TaskValidator() {
    }

    public boolean isValidText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public String getErrorMessage(String fieldName) {
        return "Please enter " + fieldName;
    }
}