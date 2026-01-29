package com.example.todolist.ui.tasklist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.data.local.TaskEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskVH> {

    public interface OnItemClick {
        void onClick(TaskEntity task);
    }

    public interface OnSelectionChanged {
        void onSelectionStarted();
        void onSelectionChanged(int selectedCount);
    }

    private final OnItemClick clickListener;
    private final OnSelectionChanged selectionListener;

    private final List<TaskEntity> items = new ArrayList<>();
    private final Set<Integer> selectedIds = new HashSet<>();
    private boolean selectionMode = false;

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public TaskAdapter(OnItemClick clickListener, OnSelectionChanged selectionListener) {
        this.clickListener = clickListener;
        this.selectionListener = selectionListener;
    }

    public void submitList(List<TaskEntity> data) {
        items.clear();
        if (data != null) items.addAll(data);

        // if list changed while selection mode, keep only still-existing ids
        if (selectionMode) {
            Set<Integer> still = new HashSet<>();
            for (TaskEntity t : items) still.add(t.id);
            selectedIds.retainAll(still);
            if (selectionListener != null) selectionListener.onSelectionChanged(getSelectedCount());
        }

        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    public void exitSelectionMode() {
        selectionMode = false;
        selectedIds.clear();
        notifyDataSetChanged();
        if (selectionListener != null) selectionListener.onSelectionChanged(0);
    }

    public int getSelectedCount() {
        return selectedIds.size();
    }

    public List<Integer> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public int getTotalCount() {
        return items.size();
    }

    public boolean isAllSelected() {
        return selectionMode && !items.isEmpty() && selectedIds.size() == items.size();
    }

    public void selectAll() {
        if (!selectionMode) selectionMode = true;
        selectedIds.clear();
        for (TaskEntity t : items) selectedIds.add(t.id);
        notifyDataSetChanged();
        if (selectionListener != null) selectionListener.onSelectionChanged(getSelectedCount());
    }

    public void deselectAll() {
        selectedIds.clear();
        notifyDataSetChanged();
        if (selectionListener != null) selectionListener.onSelectionChanged(0);
    }

    private void toggleSelected(int taskId) {
        if (selectedIds.contains(taskId)) selectedIds.remove(taskId);
        else selectedIds.add(taskId);

        notifyDataSetChanged();
        if (selectionListener != null) selectionListener.onSelectionChanged(getSelectedCount());
    }

    @NonNull
    @Override
    public TaskVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskVH holder, int position) {
        TaskEntity task = items.get(position);

        holder.tvTitle.setText(task.title);
        holder.tvDesc.setText(task.description == null ? "" : task.description);

        String dueText = (task.dueAt > 0) ? sdf.format(new Date(task.dueAt)) : "-";
        holder.tvDue.setText("Deadline: " + dueText);

        boolean isSelected = selectedIds.contains(task.id);
        holder.itemView.setAlpha(isSelected ? 0.6f : 1.0f);

        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                toggleSelected(task.id);
            } else {
                clickListener.onClick(task);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (!selectionMode) {
                selectionMode = true;
                selectedIds.clear();
                selectedIds.add(task.id);
                notifyDataSetChanged();

                if (selectionListener != null) {
                    selectionListener.onSelectionStarted();
                    selectionListener.onSelectionChanged(getSelectedCount());
                }
                return true;
            } else {
                toggleSelected(task.id);
                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TaskVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvDue;

        TaskVH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvDue = itemView.findViewById(R.id.tvDue);
        }
    }
}