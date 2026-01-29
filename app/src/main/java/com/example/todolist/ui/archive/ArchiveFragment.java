package com.example.todolist.ui.archive;

import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import com.example.todolist.ui.tasklist.TaskAdapter;
import com.example.todolist.viewmodel.TaskViewModel;

import java.util.List;

public class ArchiveFragment extends Fragment {

    private TaskViewModel vm;
    private TaskAdapter adapter;
    private ActionMode actionMode;

    public ArchiveFragment() {
        super(R.layout.fragment_archive);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rvArchive);
        TextView tvEmpty = view.findViewById(R.id.tvEmptyArchive);

        vm = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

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
                            actionMode.invalidate();
                            if (selectedCount == 0) actionMode.finish();
                        }
                    }
                }
        );

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        vm.visibleArchivedTasks.observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);

            boolean isEmpty = (tasks == null || tasks.isEmpty());
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Setup Search Menu for Archive
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                menuInflater.inflate(R.menu.menu_task_search, menu);

                MenuItem item = menu.findItem(R.id.action_search);
                SearchView searchView = (SearchView) item.getActionView();
                if (searchView != null) {
                    searchView.setQueryHint("Cari arsip...");
                    searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                        @Override
                        public boolean onQueryTextSubmit(String query) {
                            vm.setArchivedQuery(query);
                            return true;
                        }

                        @Override
                        public boolean onQueryTextChange(String newText) {
                            vm.setArchivedQuery(newText);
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
                            vm.setArchivedQuery("");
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
                mode.getMenuInflater().inflate(R.menu.menu_selection_archive, menu);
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

                if (id == R.id.action_unarchive) {
                    vm.unarchiveByIds(ids);
                    mode.finish();
                    return true;
                } else if (id == R.id.action_delete) {
                    vm.deleteByIds(ids);
                    mode.finish();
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
}