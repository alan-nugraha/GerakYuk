package com.example.gerakyuk;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_SCHEDULE_ID = "com.example.gerakyuk.extra.SCHEDULE_ID";
    private static final String TAG = "DetailActivity";
    private static final int REQUEST_EDIT = 20;

    private Schedule schedule;
    private ImageView icon;
    private TextView noteView;
    private MaterialButton doneButton;
    private GestureDetectorCompat gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle(R.string.title_detail);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        icon = findViewById(R.id.detail_icon);
        noteView = findViewById(R.id.detail_note);
        doneButton = findViewById(R.id.button_done);

        icon.setOnClickListener(v -> {
            Exercise exercise = schedule.exercise();
            Toast.makeText(this, getString(R.string.met_info, exercise.name,
                    String.format(Locale.US, "%.1f", exercise.met)), Toast.LENGTH_SHORT).show();
        });
        gestureDetector = new GestureDetectorCompat(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(@NonNull MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                return icon.performClick();
            }

            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                toggleDone();
                return true;
            }
        });
        icon.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        registerForContextMenu(noteView);

        doneButton.setOnClickListener(v -> toggleDone());
        findViewById(R.id.button_alarm).setOnClickListener(v -> Intents.setAlarm(this, schedule));
        findViewById(R.id.button_calendar).setOnClickListener(v -> Intents.addToCalendar(this, schedule));
        findViewById(R.id.row_location).setOnClickListener(v -> Intents.findPlace(this,
                schedule.location.isEmpty() ? schedule.exercise().placeQuery : schedule.location));
    }

    @Override
    protected void onResume() {
        super.onResume();
        schedule = ScheduleRepository.get().find(getIntent().getIntExtra(EXTRA_SCHEDULE_ID, 0));
        if (schedule == null) {
            Toast.makeText(this, R.string.schedule_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        bind();
    }

    private void bind() {
        Exercise exercise = schedule.exercise();
        double weight = ScheduleRepository.get().getWeight();
        icon.setImageResource(Intents.icon(exercise.id));
        ((TextView) findViewById(R.id.detail_name)).setText(exercise.name);
        ((TextView) findViewById(R.id.detail_status)).setText(schedule.done ? R.string.status_done : R.string.status_planned);
        ((TextView) findViewById(R.id.detail_date)).setText(schedule.dateText());
        ((TextView) findViewById(R.id.detail_time)).setText(schedule.timeRangeText());
        String intensity = getResources().getStringArray(R.array.intensities)[schedule.intensity];
        ((TextView) findViewById(R.id.detail_duration)).setText(
                getString(R.string.detail_duration, schedule.durationMinutes, intensity));
        ((TextView) findViewById(R.id.detail_calories)).setText(
                getString(R.string.detail_calories, schedule.calories(weight), (int) weight));
        ((TextView) findViewById(R.id.detail_repeat)).setText(schedule.repeats()
                ? getString(R.string.detail_repeat, schedule.repeatText()) : getString(R.string.detail_no_repeat));
        ((TextView) findViewById(R.id.detail_location)).setText(schedule.location.isEmpty()
                ? getString(R.string.detail_find_place, exercise.placeQuery) : schedule.location);
        noteView.setText(schedule.note.isEmpty() ? getString(R.string.detail_no_note) : schedule.note);
        noteView.setLongClickable(!schedule.note.isEmpty());
        doneButton.setText(schedule.done ? R.string.mark_undone : R.string.mark_done);
        doneButton.setIconResource(schedule.done ? R.drawable.ic_undo : R.drawable.ic_check);
        findViewById(R.id.button_alarm).setVisibility(schedule.done ? View.GONE : View.VISIBLE);
        findViewById(R.id.button_calendar).setVisibility(schedule.done ? View.GONE : View.VISIBLE);
    }

    private void toggleDone() {
        ScheduleActions.toggleDone(this, schedule);
        bind();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            Intent edit = new Intent(this, EditScheduleActivity.class);
            edit.putExtra(EditScheduleActivity.EXTRA_SCHEDULE_ID, schedule.getId());
            startActivityForResult(edit, REQUEST_EDIT);
            return true;
        } else if (id == R.id.action_share) {
            ScheduleActions.share(this, schedule);
            return true;
        } else if (id == R.id.action_delete) {
            ScheduleActions.confirmDelete(this, schedule, this::finish);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK) {
            Log.d(TAG, "Jadwal diedit");
            Toast.makeText(this, R.string.schedule_updated, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context_note, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.context_copy) {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.note), schedule.note));
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.context_share) {
            Intents.share(this, schedule.note);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
