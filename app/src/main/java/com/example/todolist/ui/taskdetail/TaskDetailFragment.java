package com.example.todolist.ui.taskdetail;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.todolist.R;
import com.example.todolist.data.local.TaskEntity;
import com.example.todolist.util.AlarmScheduler;
import com.example.todolist.viewmodel.TaskViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskDetailFragment extends Fragment {

    private TaskViewModel vm;
    private TextView tvTitle, tvDesc, tvDeadline, tvReminder;
    private Button btnEdit, btnDelete, btnArchive;

    private TaskEntity current;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public TaskDetailFragment() {
        super(R.layout.fragment_task_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        tvTitle = view.findViewById(R.id.tvTitle);
        tvDesc = view.findViewById(R.id.tvDesc);
        tvDeadline = view.findViewById(R.id.tvDeadline);
        tvReminder = view.findViewById(R.id.tvReminder);
        btnEdit = view.findViewById(R.id.btnEdit);
        btnDelete = view.findViewById(R.id.btnDelete);
        btnArchive = view.findViewById(R.id.btnArchive);

        int taskId = requireArguments().getInt("taskId", -1);
        if (taskId == -1) return;

        vm.getById(taskId, task -> {
            if (task == null) return;
            current = task;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvTitle.setText(task.title);
                    tvDesc.setText(task.description == null ? "" : task.description);

                    String dueText = task.dueAt > 0 ? sdf.format(new Date(task.dueAt)) : "-";
                    tvDeadline.setText("Deadline: " + dueText);

                    String remText = (task.hasReminder && task.remindAt > 0) ? sdf.format(new Date(task.remindAt)) : "-";
                    tvReminder.setText("Pengingat: " + remText);

                    // label tombol archive sesuai status
                    btnArchive.setText(task.isArchived ? "Batalkan Arsip" : "Arsipkan");
                    
                    // Nonaktifkan tombol edit jika tugas diarsipkan
                    btnEdit.setEnabled(!task.isArchived);
                });
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (current != null) {
                // Cancel alarm if exists before deleting
                AlarmScheduler.cancel(requireContext(), current.id);
                vm.delete(current);
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        btnEdit.setOnClickListener(v -> {
            if (current == null) return;
            Bundle b = new Bundle();
            b.putInt("taskId", current.id);
            NavHostFragment.findNavController(this).navigate(R.id.taskFormFragment, b);
        });

        btnArchive.setOnClickListener(v -> {
            if (current == null) return;

            if (current.isArchived) {
                vm.unarchiveById(current.id);
            } else {
                vm.archiveById(current.id);
            }

            // kembali ke layar sebelumnya agar list langsung terlihat berubah
            NavHostFragment.findNavController(this).popBackStack();
        });
    }
}