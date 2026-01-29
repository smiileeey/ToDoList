package com.example.todolist.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.todolist.data.local.AppDatabase;
import com.example.todolist.data.local.TaskDao;
import com.example.todolist.data.local.TaskEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    public interface Callback {
        void onResult(TaskEntity task);
    }

    public interface InsertCallback {
        void onInserted(long id);
    }

    private final TaskDao taskDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final LiveData<List<TaskEntity>> activeTasks;
    private final LiveData<List<TaskEntity>> archivedTasks;

    public TaskRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        taskDao = db.taskDao();
        activeTasks = taskDao.getActive();
        archivedTasks = taskDao.getArchived();
    }

    // Read
    public LiveData<List<TaskEntity>> getActiveTasks() {
        return activeTasks;
    }

    public LiveData<List<TaskEntity>> getArchivedTasks() {
        return archivedTasks;
    }

    public LiveData<List<TaskEntity>> searchActive(String q) {
        return taskDao.searchActive(q);
    }

    public LiveData<List<TaskEntity>> searchArchived(String q) {
        return taskDao.searchArchived(q);
    }

    public void getById(int id, Callback callback) {
        executor.execute(() -> {
            TaskEntity task = taskDao.getById(id);
            callback.onResult(task);
        });
    }

    // CRUD
    public void insert(TaskEntity task, InsertCallback callback) {
        executor.execute(() -> {
            long id = taskDao.insert(task);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(TaskEntity task) {
        executor.execute(() -> taskDao.update(task));
    }

    public void delete(TaskEntity task) {
        executor.execute(() -> taskDao.delete(task));
    }

    // Archive actions (single)
    public void archiveById(int id) {
        long now = System.currentTimeMillis();
        executor.execute(() -> taskDao.archiveById(id, now));
    }

    public void unarchiveById(int id) {
        executor.execute(() -> taskDao.unarchiveById(id));
    }

    // Batch actions (for selection mode later)
    public void archiveByIds(List<Integer> ids) {
        long now = System.currentTimeMillis();
        executor.execute(() -> taskDao.archiveByIds(ids, now));
    }

    public void unarchiveByIds(List<Integer> ids) {
        executor.execute(() -> taskDao.unarchiveByIds(ids));
    }

    public void deleteByIds(List<Integer> ids) {
        executor.execute(() -> taskDao.deleteByIds(ids));
    }
}