package com.example.gerakyuk;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.DrawableRes;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;

final class Intents {
    private static final String TAG = "Intents";

    private Intents() {
    }

    static void open(Context context, Intent intent) {
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            Log.w(TAG, "Tidak ada aplikasi untuk " + intent.getAction() + " " + intent.getData());
            Toast.makeText(context, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }

    static void share(Context context, String text) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
                .putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_via)));
    }

    static void findPlace(Context context, String query) {
        open(context, new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))));
    }

    static void openWeb(Context context, String url) {
        open(context, new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    static void setAlarm(Context context, Schedule schedule) {
        LocalTime ring = schedule.start.toLocalTime().minusMinutes(schedule.reminderMinutesBefore);
        Intent alarm = new Intent(AlarmClock.ACTION_SET_ALARM)
                .putExtra(AlarmClock.EXTRA_HOUR, ring.getHour())
                .putExtra(AlarmClock.EXTRA_MINUTES, ring.getMinute())
                .putExtra(AlarmClock.EXTRA_MESSAGE, context.getString(R.string.alarm_message, schedule.exercise().name));
        if (schedule.repeats()) {
            ArrayList<Integer> days = new ArrayList<>();
            for (DayOfWeek day : schedule.repeatDays) days.add(toCalendarDay(day));
            alarm.putExtra(AlarmClock.EXTRA_DAYS, days);
        }
        open(context, alarm);
    }

    static void addToCalendar(Context context, Schedule schedule) {
        ZoneId zone = ZoneId.systemDefault();
        Intent insert = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, schedule.start.atZone(zone).toInstant().toEpochMilli())
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, schedule.end().atZone(zone).toInstant().toEpochMilli())
                .putExtra(CalendarContract.Events.TITLE, context.getString(R.string.calendar_title, schedule.exercise().name))
                .putExtra(CalendarContract.Events.EVENT_LOCATION, schedule.location)
                .putExtra(CalendarContract.Events.DESCRIPTION, schedule.note);
        open(context, insert);
    }

    static int toCalendarDay(DayOfWeek day) {
        return day == DayOfWeek.SUNDAY ? Calendar.SUNDAY : day.getValue() + 1;
    }

    @DrawableRes
    static int icon(String exerciseId) {
        switch (exerciseId) {
            case "jalan": return R.drawable.ic_directions_walk;
            case "sepeda": return R.drawable.ic_directions_bike;
            case "renang": return R.drawable.ic_pool;
            case "gym": return R.drawable.ic_fitness_center;
            case "yoga": return R.drawable.ic_self_improvement;
            case "futsal": return R.drawable.ic_sports_soccer;
            case "badminton": return R.drawable.ic_sports_tennis;
            default: return R.drawable.ic_directions_run;
        }
    }
}
