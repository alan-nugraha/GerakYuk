package com.example.gerakyuk;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {
    public interface Listener {
        void onScheduleClick(Schedule schedule);

        boolean onScheduleLongClick(Schedule schedule);

        void onScheduleMenu(View anchor, Schedule schedule);
    }

    private final List<Schedule> items = new ArrayList<>();
    private final Listener listener;

    public ScheduleAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<Schedule> schedules) {
        items.clear();
        items.addAll(schedules);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView icon, doneIcon;
        private final TextView title, when, details;
        private final ImageButton more;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.item_icon);
            doneIcon = itemView.findViewById(R.id.item_done);
            title = itemView.findViewById(R.id.item_title);
            when = itemView.findViewById(R.id.item_when);
            details = itemView.findViewById(R.id.item_details);
            more = itemView.findViewById(R.id.item_more);
        }

        void bind(Schedule schedule) {
            Context context = itemView.getContext();
            Exercise exercise = schedule.exercise();
            icon.setImageResource(Intents.icon(exercise.id));
            title.setText(exercise.name);
            doneIcon.setVisibility(schedule.done ? View.VISIBLE : View.GONE);
            when.setText(context.getString(R.string.item_when, schedule.dateText(), schedule.timeRangeText()));

            String intensity = context.getResources().getStringArray(R.array.intensities)[schedule.intensity];
            String text = context.getString(R.string.item_details, schedule.durationMinutes, intensity,
                    schedule.calories(ScheduleRepository.get().getWeight()));
            if (schedule.repeats()) text += context.getString(R.string.item_repeat, schedule.repeatText());
            details.setText(text);

            itemView.setOnClickListener(v -> listener.onScheduleClick(schedule));
            itemView.setOnLongClickListener(v -> listener.onScheduleLongClick(schedule));
            more.setOnClickListener(v -> listener.onScheduleMenu(v, schedule));
        }
    }
}
