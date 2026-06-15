package com.example.studytaskmanager;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface StudyTaskDao {

    @Insert
    long insertTask(StudyTask task);

    @Update
    void updateTask(StudyTask task);

    @Delete
    void deleteTask(StudyTask task);

    @Query("DELETE FROM study_tasks WHERE id = :taskId")
    void deleteTaskById(int taskId);

    @Query("SELECT * FROM study_tasks ORDER BY id DESC")
    List<StudyTask> getAllTasks();

    @Query("SELECT * FROM study_tasks WHERE id = :taskId LIMIT 1")
    StudyTask getTaskById(int taskId);

    @Query("SELECT * FROM study_tasks WHERE title LIKE :searchText OR subject LIKE :searchText ORDER BY id DESC")
    List<StudyTask> searchTasks(String searchText);

    @Query("SELECT COUNT(*) FROM study_tasks")
    int getTotalTasks();

    @Query("SELECT COUNT(*) FROM study_tasks WHERE completed = 1")
    int getCompletedTasks();

    @Query("SELECT COUNT(*) FROM study_tasks WHERE completed = 0")
    int getNotCompletedTasks();

    @Query("SELECT COUNT(*) FROM study_tasks WHERE priority = :priority")
    int getTasksByPriority(String priority);

    @Query("SELECT COUNT(*) FROM study_tasks WHERE type = :type")
    int getTasksByType(String type);
}