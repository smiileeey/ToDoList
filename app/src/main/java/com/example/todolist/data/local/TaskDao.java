package com.example.todolist.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import java.util.List;

@Dao
public interface TaskDao {

    // ACTIVE tasks
    @Query("SELECT * FROM tasks WHERE isArchived = 0 ORDER BY createdAt DESC")
    LiveData<List<TaskEntity>> getActive();

    // ARCHIVED tasks
    @Query("SELECT * FROM tasks WHERE isArchived = 1 ORDER BY archivedAt DESC")
    LiveData<List<TaskEntity>> getArchived();

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    TaskEntity getById(int id);

    @Insert
    long insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    // --- Search ---
    @Query("SELECT * FROM tasks WHERE isArchived = 0 AND (title LIKE :q OR description LIKE :q) ORDER BY createdAt DESC")
    LiveData<List<TaskEntity>> searchActive(String q);

    @Query("SELECT * FROM tasks WHERE isArchived = 1 AND (title LIKE :q OR description LIKE :q) ORDER BY archivedAt DESC")
    LiveData<List<TaskEntity>> searchArchived(String q);

    // --- Batch actions (for future selection mode) ---
    @Query("UPDATE tasks SET isArchived = 1, archivedAt = :now WHERE id IN (:ids)")
    void archiveByIds(List<Integer> ids, long now);

    @Query("UPDATE tasks SET isArchived = 0, archivedAt = 0 WHERE id IN (:ids)")
    void unarchiveByIds(List<Integer> ids);

    @Query("DELETE FROM tasks WHERE id IN (:ids)")
    void deleteByIds(List<Integer> ids);

    // --- Single actions (for detail screen) ---
    @Query("UPDATE tasks SET isArchived = 1, archivedAt = :now WHERE id = :id")
    void archiveById(int id, long now);

    @Query("UPDATE tasks SET isArchived = 0, archivedAt = 0 WHERE id = :id")
    void unarchiveById(int id);
}