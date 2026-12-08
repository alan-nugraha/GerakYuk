package com.example.gerakyuk;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

final class ScheduleActions {
    private static final String TAG = "ScheduleActions";

    private ScheduleActions() {
    }

    static void toggleDone(Context context, Schedule schedule) {
        boolean done = !schedule.done;
        Schedule next = ScheduleRepository.get().setDone(schedule.getId(), done);
        Log.d(TAG, "id=" + schedule.getId() + " done=" + done + (next == null ? "" : " next=" + next.start));
        String message;
        if (!done) {
            message = context.getString(R.string.marked_undone);
        } else if (next != null) {
            message = context.getString(R.string.marked_done_next, next.dateText());
        } else {
            message = context.getString(R.string.marked_done, schedule.durationMinutes);
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    static void share(Context context, Schedule schedule) {
        Intents.share(context, schedule.toShareText(ScheduleRepository.get().getWeight()));
    }

    static void confirmDelete(Context context, Schedule schedule, Runnable onDeleted) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.delete_title)
                .setMessage(context.getString(R.string.delete_message, schedule.exercise().name, schedule.dateText()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    ScheduleRepository.get().remove(schedule.getId());
                    Log.d(TAG, "Dihapus id=" + schedule.getId());
                    Toast.makeText(context, R.string.deleted, Toast.LENGTH_SHORT).show();
                    onDeleted.run();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
