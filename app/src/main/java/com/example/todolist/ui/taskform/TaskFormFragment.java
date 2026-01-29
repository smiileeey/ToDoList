package com.example.todolist.ui.taskform;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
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
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TaskFormFragment extends Fragment {

    private TaskViewModel vm;

    private TextInputEditText etTitle, etDesc;
    private Button btnPickDate, btnPickTime, btnSave;
    private TextView tvDeadlinePreview;
    private Spinner spReminder;

    private final Calendar dueCal = Calendar.getInstance();
    private boolean datePicked = false;
    private boolean timePicked = false;
    private int editTaskId = -1;

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public TaskFormFragment() {
        super(R.layout.fragment_task_form);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        etTitle = view.findViewById(R.id.etTitle);
        etDesc = view.findViewById(R.id.etDesc);
        btnPickDate = view.findViewById(R.id.btnPickDate);
        btnPickTime = view.findViewById(R.id.btnPickTime);
        btnSave = view.findViewById(R.id.btnSave);
        tvDeadlinePreview = view.findViewById(R.id.tvDeadlinePreview);
        spReminder = view.findViewById(R.id.spReminder);

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.reminder_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spReminder.setAdapter(adapter);

        if (getArguments() != null) {
            editTaskId = getArguments().getInt("taskId", -1);
            if (editTaskId != -1) {
                loadTaskForEdit(editTaskId);
            }
        }

        btnPickDate.setOnClickListener(v -> openDatePicker());
        btnPickTime.setOnClickListener(v -> openTimePicker());

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void loadTaskForEdit(int id) {
        vm.getById(id, task -> {
            if (task == null) return;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    etTitle.setText(task.title);
                    etDesc.setText(task.description);

                    if (task.dueAt > 0) {
                        dueCal.setTimeInMillis(task.dueAt);
                        datePicked = true;
                        timePicked = true;
                        updatePreview();
                    }

                    // set spinner reminder
                    if (!task.hasReminder) {
                        spReminder.setSelection(0);
                    } else {
                        long diff = task.dueAt - task.remindAt;
                        if (diff == 0) spReminder.setSelection(1);
                        else if (diff == 10 * 60 * 1000L) spReminder.setSelection(2);
                        else if (diff == 60 * 60 * 1000L) spReminder.setSelection(3);
                        else if (diff == 24 * 60 * 60 * 1000L) spReminder.setSelection(4);
                    }

                    btnSave.setText("Update");
                });
            }
        });
    }

    private void openDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(
                requireContext(),
                (dp, year, month, day) -> {
                    dueCal.set(Calendar.YEAR, year);
                    dueCal.set(Calendar.MONTH, month);
                    dueCal.set(Calendar.DAY_OF_MONTH, day);
                    datePicked = true;
                    updatePreview();
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );
        dlg.show();
    }

    private void openTimePicker() {
        Calendar now = Calendar.getInstance();
        TimePickerDialog dlg = new TimePickerDialog(
                requireContext(),
                (tp, hour, minute) -> {
                    dueCal.set(Calendar.HOUR_OF_DAY, hour);
                    dueCal.set(Calendar.MINUTE, minute);
                    dueCal.set(Calendar.SECOND, 0);
                    dueCal.set(Calendar.MILLISECOND, 0);
                    timePicked = true;
                    updatePreview();
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true
        );
        dlg.show();
    }

    private void updatePreview() {
        if (datePicked && timePicked) {
            tvDeadlinePreview.setText("Deadline: " + sdf.format(new Date(dueCal.getTimeInMillis())));
        } else {
            tvDeadlinePreview.setText("Deadline: -");
        }
    }

    private void saveTask() {
        final String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        final String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

        if (title.isEmpty()) {
            etTitle.setError("Judul wajib diisi");
            return;
        }

        long dueAt = 0L;
        if (datePicked && timePicked) {
            dueAt = dueCal.getTimeInMillis();
        }

        int pos = spReminder.getSelectedItemPosition();
        final boolean hasReminder = pos != 0 && dueAt > 0;
        long tempRemindAt = 0L;

        if (hasReminder) {
            long offsetMs;
            switch (pos) {
                case 1: offsetMs = 0L; break;
                case 2: offsetMs = 10L * 60L * 1000L; break;
                case 3: offsetMs = 60L * 60L * 1000L; break;
                case 4: offsetMs = 24L * 60L * 60L * 1000L; break;
                default: offsetMs = 0L;
            }
            tempRemindAt = Math.max(0L, dueAt - offsetMs);
        }
        
        final long remindAt = tempRemindAt;
        final long finalDueAt = dueAt;

        if (editTaskId == -1) {
            // CREATE
            TaskEntity task = new TaskEntity(title, desc, finalDueAt, remindAt, hasReminder);
            vm.insert(task, id -> {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (hasReminder) {
                            AlarmScheduler.schedule(requireContext(), (int) id, remindAt, title);
                        }
                        NavHostFragment.findNavController(this).popBackStack();
                    });
                }
            });
        } else {
            // UPDATE
            AlarmScheduler.cancel(requireContext(), editTaskId);
            TaskEntity task = new TaskEntity(title, desc, finalDueAt, remindAt, hasReminder);
            task.id = editTaskId;
            vm.update(task);
            if (hasReminder) {
                AlarmScheduler.schedule(requireContext(), editTaskId, remindAt, title);
            }
            NavHostFragment.findNavController(this).popBackStack();
        }
    }
}