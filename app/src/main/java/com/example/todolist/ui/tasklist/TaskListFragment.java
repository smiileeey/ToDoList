package com.example.todolist.ui.tasklist;

import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.viewmodel.TaskViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class TaskListFragment extends Fragment {

    private TaskViewModel vm;
    private TaskAdapter adapter;
    private ActionMode actionMode;

    public TaskListFragment() {
        super(R.layout.fragment_task_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rvTasks);
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);
        Button btnArchive = view.findViewById(R.id.btnArchive);

        adapter = new TaskAdapter(
                task -> {
                    Bundle b = new Bundle();
                    b.putInt("taskId", task.id);
                    NavHostFragment.findNavController(this).navigate(R.id.taskDetailFragment, b);
                },
                new TaskAdapter.OnSelectionChanged() {
                    @Override
                    public void onSelectionStarted() {
                        startSelectionMode();
                    }

                    @Override
                    public void onSelectionChanged(int selectedCount) {
                        if (actionMode != null) {
                            actionMode.setTitle(selectedCount + " dipilih");
                            actionMode.invalidate(); // refresh label Pilih Semua/Batal
                            if (selectedCount == 0) actionMode.finish();
                        }
                    }
                }
        );

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);
        
        vm.visibleActiveTasks.observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);

            boolean isEmpty = (tasks == null || tasks.isEmpty());
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        fab.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.taskFormFragment);
        });

        btnArchive.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.archiveFragment);
        });

        // Setup Search Menu
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                menuInflater.inflate(R.menu.menu_task_search, menu);

                MenuItem item = menu.findItem(R.id.action_search);
                SearchView searchView = (SearchView) item.getActionView();
                if (searchView != null) {
                    searchView.setQueryHint("Cari tugas...");
                    searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                        @Override
                        public boolean onQueryTextSubmit(String query) {
                            vm.setActiveQuery(query);
                            return true;
                        }

                        @Override
                        public boolean onQueryTextChange(String newText) {
                            vm.setActiveQuery(newText);
                            return true;
                        }
                    });

                    item.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                        @Override
                        public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                            return true;
                        }

                        @Override
                        public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                            vm.setActiveQuery("");
                            return true;
                        }
                    });
                }
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void startSelectionMode() {
        if (actionMode != null) return;

        actionMode = requireActivity().startActionMode(new ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                mode.getMenuInflater().inflate(R.menu.menu_selection_active, menu);
                mode.setTitle(adapter.getSelectedCount() + " dipilih");
                return true;
            }

            @Override
            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                MenuItem selectAll = menu.findItem(R.id.action_select_all);
                if (selectAll != null) {
                    selectAll.setTitle(adapter.isAllSelected() ? "Batal Pilih Semua" : "Pilih Semua");
                }
                return true;
            }

            @Override
            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.action_select_all) {
                    if (adapter.isAllSelected()) adapter.deselectAll();
                    else adapter.selectAll();
                    return true;
                }

                List<Integer> ids = adapter.getSelectedIds();
                if (ids.isEmpty()) {
                    mode.finish();
                    return true;
                }

                if (id == R.id.action_archive) {
                    vm.archiveByIds(ids);
                    mode.finish();
                    return true;
                } else if (id == R.id.action_delete) {
                    confirmBulkDelete(ids);
                    return true;
                }

                return false;
            }

            @Override
            public void onDestroyActionMode(ActionMode mode) {
                actionMode = null;
                adapter.exitSelectionMode();
            }
        });
    }

    private void confirmBulkDelete(List<Integer> ids) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Tugas")
                .setMessage("Hapus " + ids.size() + " tugas yang dipilih?")
                .setPositiveButton("Hapus", (d, which) -> {
                    vm.deleteByIds(ids);
                    if (actionMode != null) actionMode.finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}