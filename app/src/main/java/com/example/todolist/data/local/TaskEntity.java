package com.example.todolist.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String description;

    // deadline & reminder
    public long dueAt;        // deadline timestamp (ms)
    public long remindAt;     // reminder timestamp (ms)
    public boolean hasReminder;

    public boolean isCompleted;
    public long createdAt;

    // NEW (v2) — archive support (future-proof, no data duplication)
    public boolean isArchived;  // 0 = active, 1 = archived
    public long archivedAt;     // timestamp when archived (ms), 0 if not archived

    public TaskEntity(String title, String description, long dueAt, long remindAt, boolean hasReminder) {
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.remindAt = remindAt;
        this.hasReminder = hasReminder;

        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();

        // default for new tasks
        this.isArchived = false;
        this.archivedAt = 0L;
    }
}