package com.example.gerakyuk;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScheduleListFragment extends Fragment implements ScheduleAdapter.Listener {
    private static final String ARG_FILTER = "filter";

    private int filter;
    private ScheduleAdapter adapter;
    private View emptyView;
    private ActionMode actionMode;
    private Schedule selected;

    public static ScheduleListFragment newInstance(int filter) {
        ScheduleListFragment fragment = new ScheduleListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_FILTER, filter);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        filter = requireArguments().getInt(ARG_FILTER);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        adapter = new ScheduleAdapter(this);
        recyclerView.setAdapter(adapter);

        emptyView = view.findViewById(R.id.empty);
        boolean doneTab = filter == ScheduleRepository.FILTER_DONE;
        ((TextView) view.findViewById(R.id.empty_title)).setText(doneTab ? R.string.empty_done_title : R.string.empty_title);
        ((TextView) view.findViewById(R.id.empty_message)).setText(doneTab ? R.string.empty_done_message : R.string.empty_message);
        Button emptyAction = view.findViewById(R.id.empty_action);
        emptyAction.setVisibility(doneTab ? View.GONE : View.VISIBLE);
        emptyAction.setOnClickListener(v -> ((MainActivity) requireActivity()).openNewSchedule());
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (actionMode != null) actionMode.finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        adapter = null;
        emptyView = null;
    }

    void refresh() {
        if (adapter == null) return;
        List<Schedule> schedules = ScheduleRepository.get().list(filter);
        adapter.submit(schedules);
        emptyView.setVisibility(schedules.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void notifyChanged() {
        ((MainActivity) requireActivity()).onSchedulesChanged();
    }

    @Override
    public void onScheduleClick(Schedule schedule) {
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_SCHEDULE_ID, schedule.getId());
        startActivity(intent);
    }

    @Override
    public void onScheduleMenu(View anchor, Schedule schedule) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_item_popup, popup.getMenu());
        popup.getMenu().findItem(R.id.action_done).setTitle(schedule.done ? R.string.mark_undone : R.string.mark_done);
        popup.setOnMenuItemClickListener(item -> onAction(item.getItemId(), schedule));
        popup.show();
    }

    @Override
    public boolean onScheduleLongClick(Schedule schedule) {
        if (actionMode != null) return false;
        selected = schedule;
        actionMode = ((AppCompatActivity) requireActivity()).startSupportActionMode(actionModeCallback);
        if (actionMode != null) actionMode.setTitle(schedule.exercise().name);
        return true;
    }

    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.menu_action_mode, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            MenuItem done = menu.findItem(R.id.action_done);
            done.setTitle(selected.done ? R.string.mark_undone : R.string.mark_done);
            done.setIcon(selected.done ? R.drawable.ic_undo : R.drawable.ic_check);
            return true;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            boolean handled = onAction(item.getItemId(), selected);
            if (handled) mode.finish();
            return handled;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            selected = null;
        }
    };

    private boolean onAction(int id, Schedule schedule) {
        if (id == R.id.action_detail) {
            onScheduleClick(schedule);
        } else if (id == R.id.action_done) {
            ScheduleActions.toggleDone(requireContext(), schedule);
            notifyChanged();
        } else if (id == R.id.action_share) {
            ScheduleActions.share(requireContext(), schedule);
        } else if (id == R.id.action_delete) {
            ScheduleActions.confirmDelete(requireContext(), schedule, this::notifyChanged);
        } else {
            return false;
        }
        return true;
    }
}
