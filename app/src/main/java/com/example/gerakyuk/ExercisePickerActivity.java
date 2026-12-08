package com.example.gerakyuk;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExercisePickerActivity extends AppCompatActivity {
    public static final String EXTRA_EXERCISE_ID = "com.example.gerakyuk.extra.EXERCISE_ID";
    private static final String TAG = "ExercisePicker";
    private static final int PREVIEW_MINUTES = 30;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_picker);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String selectedId = getIntent().getStringExtra(EXTRA_EXERCISE_ID);
        RecyclerView list = findViewById(R.id.recyclerview);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        list.setAdapter(new ExerciseAdapter(selectedId));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void pick(Exercise exercise) {
        Log.d(TAG, "Dipilih: " + exercise.id);
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_EXERCISE_ID, exercise.id));
        finish();
    }

    private class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.Holder> {
        private final String selectedId;

        ExerciseAdapter(String selectedId) {
            this.selectedId = selectedId;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            Exercise exercise = Exercise.CATALOG.get(position);
            Schedule preview = new Schedule(exercise.id, null);
            preview.durationMinutes = PREVIEW_MINUTES;
            holder.icon.setImageResource(Intents.icon(exercise.id));
            holder.name.setText(exercise.name);
            holder.description.setText(exercise.description);
            holder.calories.setText(getString(R.string.exercise_calories,
                    preview.calories(ScheduleRepository.get().getWeight()), PREVIEW_MINUTES));
            holder.check.setVisibility(exercise.id.equals(selectedId) ? View.VISIBLE : View.GONE);
            holder.itemView.setOnClickListener(v -> pick(exercise));
        }

        @Override
        public int getItemCount() {
            return Exercise.CATALOG.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final ImageView icon, check;
            final TextView name, description, calories;

            Holder(@NonNull View itemView) {
                super(itemView);
                icon = itemView.findViewById(R.id.item_icon);
                check = itemView.findViewById(R.id.item_check);
                name = itemView.findViewById(R.id.item_name);
                description = itemView.findViewById(R.id.item_description);
                calories = itemView.findViewById(R.id.item_calories);
            }
        }
    }
}
