package com.example.gerakyuk;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Space;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;

public class EditScheduleActivity extends AppCompatActivity {
    public static final String EXTRA_SCHEDULE_ID = "com.example.gerakyuk.extra.SCHEDULE_ID";
    private static final String TAG = "EditScheduleActivity";
    private static final int REQUEST_EXERCISE = 10;
    private static final String STATE_EXERCISE = "state_exercise";
    private static final String STATE_DATE = "state_date";
    private static final String STATE_TIME = "state_time";
    private static final String STATE_REPEAT = "state_repeat";
    private static final int[] INTENSITY_IDS = {R.id.intensity_light, R.id.intensity_moderate, R.id.intensity_vigorous};
    private static final DateTimeFormatter DATE_BUTTON = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Schedule.ID);

    private Schedule original;
    private String exerciseId;
    private LocalDate date;
    private LocalTime time;
    private final List<CheckBox> repeatChecks = new ArrayList<>();

    private ImageView exerciseIcon;
    private TextView exerciseName, exerciseError, timeError, durationLabel;
    private Button dateButton, timeButton;
    private SeekBar durationSeek;
    private RadioGroup intensityGroup;
    private MaterialSwitch reminderSwitch;
    private Spinner reminderSpinner;
    private EditText locationEdit, noteEdit;
    private int[] reminderMinutes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate savedInstanceState=" + (savedInstanceState != null));
        setContentView(R.layout.activity_edit_schedule);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        int editId = getIntent().getIntExtra(EXTRA_SCHEDULE_ID, 0);
        original = editId == 0 ? null : ScheduleRepository.get().find(editId);
        if (editId != 0 && original == null) {
            Toast.makeText(this, R.string.schedule_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setTitle(original == null ? R.string.title_new : R.string.title_edit);

        exerciseIcon = findViewById(R.id.exercise_icon);
        exerciseName = findViewById(R.id.exercise_name);
        exerciseError = findViewById(R.id.exercise_error);
        timeError = findViewById(R.id.time_error);
        dateButton = findViewById(R.id.button_date);
        timeButton = findViewById(R.id.button_time);
        durationSeek = findViewById(R.id.seek_duration);
        durationLabel = findViewById(R.id.label_duration);
        intensityGroup = findViewById(R.id.radio_intensity);
        reminderSwitch = findViewById(R.id.switch_reminder);
        reminderSpinner = findViewById(R.id.spinner_reminder);
        locationEdit = findViewById(R.id.edit_location);
        noteEdit = findViewById(R.id.edit_note);
        reminderMinutes = getResources().getIntArray(R.array.reminder_minutes);

        findViewById(R.id.exercise_row).setOnClickListener(v -> pickExercise());
        dateButton.setOnClickListener(v -> new DatePickerFragment().show(getSupportFragmentManager(), "date"));
        timeButton.setOnClickListener(v -> new TimePickerFragment().show(getSupportFragmentManager(), "time"));

        durationSeek.setMax((Schedule.MAX_DURATION - Schedule.MIN_DURATION) / Schedule.DURATION_STEP);
        durationSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateDurationLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        ArrayAdapter<CharSequence> reminderAdapter = ArrayAdapter.createFromResource(
                this, R.array.reminder_labels, android.R.layout.simple_spinner_item);
        reminderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reminderSpinner.setAdapter(reminderAdapter);
        reminderSwitch.setOnCheckedChangeListener((button, isChecked) -> reminderSpinner.setEnabled(isChecked));

        buildRepeatCheckBoxes();

        if (savedInstanceState != null) {
            exerciseId = savedInstanceState.getString(STATE_EXERCISE);
            date = BundleCompat.getSerializable(savedInstanceState, STATE_DATE, LocalDate.class);
            time = BundleCompat.getSerializable(savedInstanceState, STATE_TIME, LocalTime.class);
            boolean[] repeat = savedInstanceState.getBooleanArray(STATE_REPEAT);
            if (repeat != null) {
                for (int i = 0; i < repeat.length; i++) repeatChecks.get(i).setChecked(repeat[i]);
            }
        } else if (original != null) {
            fillForm(original);
        } else {
            durationSeek.setProgress((30 - Schedule.MIN_DURATION) / Schedule.DURATION_STEP);
            exerciseId = exerciseFromLink(getIntent());
        }
        reminderSpinner.setEnabled(reminderSwitch.isChecked());
        updateExercise();
        updateDateTimeButtons();
        updateDurationLabel();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmDiscard();
            }
        });
    }

    private String exerciseFromLink(Intent intent) {
        Uri data = intent.getData();
        if (!Intent.ACTION_VIEW.equals(intent.getAction()) || data == null) return null;
        Log.d(TAG, "Dibuka dari link " + data);
        Exercise exercise = Exercise.find(data.getLastPathSegment());
        if (exercise == null) {
            Toast.makeText(this, R.string.exercise_unknown, Toast.LENGTH_SHORT).show();
            return null;
        }
        return exercise.id;
    }

    private void fillForm(Schedule s) {
        exerciseId = s.exerciseId;
        date = s.start.toLocalDate();
        time = s.start.toLocalTime();
        durationSeek.setProgress((s.durationMinutes - Schedule.MIN_DURATION) / Schedule.DURATION_STEP);
        intensityGroup.check(INTENSITY_IDS[s.intensity]);
        DayOfWeek[] days = DayOfWeek.values();
        for (int i = 0; i < days.length; i++) repeatChecks.get(i).setChecked(s.repeatDays.contains(days[i]));
        reminderSwitch.setChecked(s.reminder);
        for (int i = 0; i < reminderMinutes.length; i++) {
            if (reminderMinutes[i] == s.reminderMinutesBefore) reminderSpinner.setSelection(i);
        }
        locationEdit.setText(s.location);
        noteEdit.setText(s.note);
    }

    private void buildRepeatCheckBoxes() {
        LinearLayout container = findViewById(R.id.repeat_container);
        int perRow = 4;
        LinearLayout row = null;
        for (DayOfWeek day : DayOfWeek.values()) {
            if (repeatChecks.size() % perRow == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                container.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            CheckBox check = new CheckBox(this);
            check.setText(day.getDisplayName(TextStyle.SHORT, Schedule.ID));
            check.setContentDescription(day.getDisplayName(TextStyle.FULL, Schedule.ID));
            check.setMinHeight(getResources().getDimensionPixelSize(R.dimen.touch_target));
            row.addView(check, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            repeatChecks.add(check);
        }
        row.addView(new Space(this), new LinearLayout.LayoutParams(0, 0, 1f));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_EXERCISE, exerciseId);
        outState.putSerializable(STATE_DATE, date);
        outState.putSerializable(STATE_TIME, time);
        boolean[] repeat = new boolean[repeatChecks.size()];
        for (int i = 0; i < repeat.length; i++) repeat[i] = repeatChecks.get(i).isChecked();
        outState.putBooleanArray(STATE_REPEAT, repeat);
        Log.d(TAG, "onSaveInstanceState exercise=" + exerciseId + " date=" + date + " time=" + time);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updateDurationLabel();
        reminderSpinner.setEnabled(reminderSwitch.isChecked());
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    @SuppressWarnings("deprecation")
    private void pickExercise() {
        Intent intent = new Intent(this, ExercisePickerActivity.class);
        intent.putExtra(ExercisePickerActivity.EXTRA_EXERCISE_ID, exerciseId);
        startActivityForResult(intent, REQUEST_EXERCISE);
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EXERCISE && resultCode == RESULT_OK && data != null) {
            exerciseId = data.getStringExtra(ExercisePickerActivity.EXTRA_EXERCISE_ID);
            Log.d(TAG, "Latihan dari picker: " + exerciseId);
            updateExercise();
        }
    }

    private void updateExercise() {
        Exercise exercise = exerciseId == null ? null : Exercise.find(exerciseId);
        exerciseIcon.setImageResource(exercise == null ? R.drawable.ic_fitness_center : Intents.icon(exercise.id));
        exerciseName.setText(exercise == null ? getString(R.string.pick_exercise) : exercise.name);
        if (exercise != null) exerciseError.setVisibility(View.GONE);
    }

    void onDatePicked(LocalDate picked) {
        date = picked;
        updateDateTimeButtons();
    }

    void onTimePicked(LocalTime picked) {
        time = picked;
        updateDateTimeButtons();
    }

    private void updateDateTimeButtons() {
        dateButton.setText(date == null ? getString(R.string.pick_date) : date.format(DATE_BUTTON));
        timeButton.setText(time == null ? getString(R.string.pick_time) : time.toString());
        if (date != null && time != null) timeError.setVisibility(View.GONE);
    }

    private int duration() {
        return Schedule.MIN_DURATION + durationSeek.getProgress() * Schedule.DURATION_STEP;
    }

    private void updateDurationLabel() {
        durationLabel.setText(getString(R.string.duration_value, duration()));
    }

    public void saveSchedule(View view) {
        save();
    }

    private void save() {
        if (exerciseId == null) {
            showError(exerciseError, getString(R.string.error_exercise), findViewById(R.id.exercise_row));
            return;
        }
        if (date == null || time == null) {
            showError(timeError, getString(R.string.error_time_empty), date == null ? dateButton : timeButton);
            return;
        }
        LocalDateTime start = LocalDateTime.of(date, time);
        if (original == null && start.isBefore(LocalDateTime.now())) {
            showError(timeError, getString(R.string.error_time_past), timeButton);
            return;
        }

        Schedule schedule = new Schedule(exerciseId, start);
        schedule.durationMinutes = duration();
        schedule.intensity = intensityGroup.indexOfChild(findViewById(intensityGroup.getCheckedRadioButtonId()));
        DayOfWeek[] days = DayOfWeek.values();
        for (int i = 0; i < days.length; i++) {
            if (repeatChecks.get(i).isChecked()) schedule.repeatDays.add(days[i]);
        }
        schedule.reminder = reminderSwitch.isChecked();
        schedule.reminderMinutesBefore = schedule.reminder ? reminderMinutes[reminderSpinner.getSelectedItemPosition()] : 0;
        schedule.location = locationEdit.getText().toString().trim();
        schedule.note = noteEdit.getText().toString().trim();
        if (original != null) {
            schedule.id = original.id;
            schedule.done = original.done;
        }
        boolean alarmNeeded = schedule.reminder && !schedule.done && alarmChanged(schedule);
        ScheduleRepository.get().save(schedule);
        Log.d(TAG, "save id=" + schedule.id + " " + exerciseId + " " + start + " alarm=" + alarmNeeded);

        setResult(RESULT_OK, new Intent().putExtra(EXTRA_SCHEDULE_ID, schedule.id));
        if (alarmNeeded) Intents.setAlarm(this, schedule);
        finish();
    }

    private boolean alarmChanged(Schedule updated) {
        return original == null || !original.reminder
                || !original.start.toLocalTime().equals(updated.start.toLocalTime())
                || original.reminderMinutesBefore != updated.reminderMinutesBefore
                || !original.repeatDays.equals(updated.repeatDays);
    }

    private void showError(TextView errorView, String message, View field) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
        field.requestFocus();
        field.getParent().requestChildFocus(field, field);
    }

    private void confirmDiscard() {
        boolean untouched = original == null && exerciseId == null && date == null && time == null
                && locationEdit.getText().toString().trim().isEmpty() && noteEdit.getText().toString().trim().isEmpty();
        if (untouched) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_message)
                .setPositiveButton(R.string.discard, (dialog, which) -> finish())
                .setNegativeButton(R.string.keep_editing, null)
                .show();
    }

    public static class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {
        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            LocalDate current = host().date != null ? host().date : LocalDate.now();
            DatePickerDialog dialog = new DatePickerDialog(requireContext(), this,
                    current.getYear(), current.getMonthValue() - 1, current.getDayOfMonth());
            if (host().original == null) {
                dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            }
            return dialog;
        }

        @Override
        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
            host().onDatePicked(LocalDate.of(year, month + 1, dayOfMonth));
        }

        private EditScheduleActivity host() {
            return (EditScheduleActivity) requireActivity();
        }
    }

    public static class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {
        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            LocalTime current = host().time != null ? host().time : LocalTime.of(6, 0);
            return new TimePickerDialog(requireContext(), this,
                    current.getHour(), current.getMinute(), DateFormat.is24HourFormat(requireContext()));
        }

        @Override
        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            host().onTimePicked(LocalTime.of(hourOfDay, minute));
        }

        private EditScheduleActivity host() {
            return (EditScheduleActivity) requireActivity();
        }
    }
}
