package com.example.todolist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.todolist.data.local.TaskEntity;
import com.example.todolist.data.repository.TaskRepository;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;

    // base lists (non-search)
    private final LiveData<List<TaskEntity>> activeTasks;
    private final LiveData<List<TaskEntity>> archivedTasks;

    // query state
    private final MutableLiveData<String> activeQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> archivedQuery = new MutableLiveData<>("");

    // visible lists (search-aware) — UI cukup observe ini saja (tidak numpuk)
    public final LiveData<List<TaskEntity>> visibleActiveTasks;
    public final LiveData<List<TaskEntity>> visibleArchivedTasks;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);

        activeTasks = repository.getActiveTasks();
        archivedTasks = repository.getArchivedTasks();

        visibleActiveTasks = Transformations.switchMap(activeQuery, q -> {
            if (q == null || q.trim().isEmpty()) return activeTasks;
            return repository.searchActive("%" + q.trim() + "%");
        });

        visibleArchivedTasks = Transformations.switchMap(archivedQuery, q -> {
            if (q == null || q.trim().isEmpty()) return archivedTasks;
            return repository.searchArchived("%" + q.trim() + "%");
        });
    }

    // Set query from SearchView
    public void setActiveQuery(String q) {
        activeQuery.setValue(q == null ? "" : q);
    }

    public void setArchivedQuery(String q) {
        archivedQuery.setValue(q == null ? "" : q);
    }

    // keep these (optional, still useful)
    public LiveData<List<TaskEntity>> getActiveTasks() { return activeTasks; }
    public LiveData<List<TaskEntity>> getArchivedTasks() { return archivedTasks; }

    // get by id
    public void getById(int id, TaskRepository.Callback callback) {
        repository.getById(id, callback);
    }

    // CRUD
    public void insert(TaskEntity task, TaskRepository.InsertCallback callback) { 
        repository.insert(task, callback); 
    }
    
    public void update(TaskEntity task) { repository.update(task); }
    public void delete(TaskEntity task) { repository.delete(task); }

    // Archive actions
    public void archiveById(int id) { repository.archiveById(id); }
    public void unarchiveById(int id) { repository.unarchiveById(id); }

    // Batch actions (selection mode later)
    public void archiveByIds(List<Integer> ids) { repository.archiveByIds(ids); }
    public void unarchiveByIds(List<Integer> ids) { repository.unarchiveByIds(ids); }
    public void deleteByIds(List<Integer> ids) { repository.deleteByIds(ids); }
}