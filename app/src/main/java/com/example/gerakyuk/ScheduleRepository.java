package com.example.gerakyuk;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScheduleRepository {
    public static final int FILTER_UPCOMING = 0;
    public static final int FILTER_DONE = 1;
    public static final int FILTER_ALL = 2;

    public static final int WEEKLY_TARGET_MINUTES = 150;
    public static final double MIN_WEIGHT = 30, MAX_WEIGHT = 200, DEFAULT_WEIGHT = 60;

    private static ScheduleRepository instance;

    private final List<Schedule> schedules = new ArrayList<>();
    private int nextId = 1;
    private double weightKg = DEFAULT_WEIGHT;

    ScheduleRepository() {
    }

    public static synchronized ScheduleRepository get() {
        if (instance == null) instance = new ScheduleRepository();
        return instance;
    }

    public Schedule save(Schedule schedule) {
        if (schedule.id == 0) {
            schedule.id = nextId++;
            schedules.add(schedule);
            return schedule;
        }
        for (int i = 0; i < schedules.size(); i++) {
            if (schedules.get(i).id == schedule.id) {
                schedules.set(i, schedule);
                return schedule;
            }
        }
        throw new IllegalArgumentException("Jadwal tidak ditemukan: " + schedule.id);
    }

    public Schedule find(int id) {
        for (Schedule schedule : schedules) {
            if (schedule.id == id) return schedule;
        }
        return null;
    }

    public boolean remove(int id) {
        return schedules.removeIf(s -> s.id == id);
    }

    public List<Schedule> list(int filter) {
        List<Schedule> result = new ArrayList<>();
        for (Schedule schedule : schedules) {
            if (filter == FILTER_ALL || (filter == FILTER_DONE) == schedule.done) result.add(schedule);
        }
        Comparator<Schedule> byStart = Comparator.comparing(s -> s.start);
        result.sort(filter == FILTER_DONE ? byStart.reversed() : byStart);
        return result;
    }

    public Schedule setDone(int id, boolean done) {
        Schedule schedule = find(id);
        if (schedule == null) return null;
        schedule.done = done;
        if (!done || !schedule.repeats()) return null;
        for (Schedule other : schedules) {
            if (!other.done && other.exerciseId.equals(schedule.exerciseId)
                    && other.start.equals(schedule.nextOccurrence())) {
                return null;
            }
        }
        return save(schedule.copyForNextOccurrence());
    }

    public int clearDone() {
        int before = schedules.size();
        schedules.removeIf(s -> s.done);
        return before - schedules.size();
    }

    public int weeklyMinutes(LocalDate today) {
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate nextMonday = monday.plusWeeks(1);
        int total = 0;
        for (Schedule schedule : schedules) {
            LocalDate date = schedule.start.toLocalDate();
            if (schedule.done && !date.isBefore(monday) && date.isBefore(nextMonday)) {
                total += schedule.durationMinutes;
            }
        }
        return total;
    }

    public static int weeklyPercent(int minutes) {
        return Math.min(100, minutes * 100 / WEEKLY_TARGET_MINUTES);
    }

    public double getWeight() {
        return weightKg;
    }

    public boolean setWeight(double kg) {
        if (Double.isNaN(kg) || kg < MIN_WEIGHT || kg > MAX_WEIGHT) return false;
        weightKg = kg;
        return true;
    }
}
