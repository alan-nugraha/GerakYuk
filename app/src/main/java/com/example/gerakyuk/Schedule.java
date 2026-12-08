package com.example.gerakyuk;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public class Schedule {
    public static final int INTENSITY_LIGHT = 0;
    public static final int INTENSITY_MODERATE = 1;
    public static final int INTENSITY_VIGOROUS = 2;
    private static final double[] INTENSITY_FACTOR = {0.8, 1.0, 1.2};

    public static final int MIN_DURATION = 15;
    public static final int MAX_DURATION = 120;
    public static final int DURATION_STEP = 5;

    static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", ID);

    int id;
    public String exerciseId;
    public LocalDateTime start;
    public int durationMinutes = 30;
    public int intensity = INTENSITY_MODERATE;
    public final Set<DayOfWeek> repeatDays = EnumSet.noneOf(DayOfWeek.class);
    public boolean reminder;
    public int reminderMinutesBefore;
    public String location = "";
    public String note = "";
    public boolean done;

    public Schedule(String exerciseId, LocalDateTime start) {
        this.exerciseId = exerciseId;
        this.start = start;
    }

    public int getId() {
        return id;
    }

    public Exercise exercise() {
        return Exercise.find(exerciseId);
    }

    public LocalDateTime end() {
        return start.plusMinutes(durationMinutes);
    }

    public boolean repeats() {
        return !repeatDays.isEmpty();
    }

    public int calories(double weightKg) {
        return (int) Math.round(exercise().met * INTENSITY_FACTOR[intensity] * weightKg * durationMinutes / 60.0);
    }

    public LocalDateTime nextOccurrence() {
        if (!repeats()) return null;
        LocalDate date = start.toLocalDate().plusDays(1);
        while (!repeatDays.contains(date.getDayOfWeek())) date = date.plusDays(1);
        return LocalDateTime.of(date, start.toLocalTime());
    }

    Schedule copyForNextOccurrence() {
        Schedule next = new Schedule(exerciseId, nextOccurrence());
        next.durationMinutes = durationMinutes;
        next.intensity = intensity;
        next.repeatDays.addAll(repeatDays);
        next.reminder = reminder;
        next.reminderMinutesBefore = reminderMinutesBefore;
        next.location = location;
        next.note = note;
        return next;
    }

    public String repeatText() {
        StringBuilder text = new StringBuilder();
        for (DayOfWeek day : repeatDays) {
            if (text.length() > 0) text.append(", ");
            text.append(day.getDisplayName(TextStyle.SHORT, ID));
        }
        return text.toString();
    }

    public String dateText() {
        return start.format(DATE);
    }

    public String timeRangeText() {
        return start.format(TIME) + " - " + end().format(TIME);
    }

    public String toShareText(double weightKg) {
        StringBuilder text = new StringBuilder()
                .append(done ? "Selesai latihan " : "Jadwal latihan ").append(exercise().name).append('\n')
                .append(dateText()).append(", ").append(timeRangeText()).append('\n')
                .append(durationMinutes).append(" menit, sekitar ").append(calories(weightKg)).append(" kkal");
        if (repeats()) text.append("\nRutin setiap ").append(repeatText());
        if (!location.isEmpty()) text.append("\nLokasi: ").append(location);
        return text.append("\n#GerakYuk").toString();
    }
}
