package com.example.gerakyuk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Calendar;

@RunWith(JUnit4.class)
public class ScheduleTest {
    private static final LocalDateTime MONDAY_0630 = LocalDateTime.of(2026, 12, 14, 6, 30);
    private Schedule run;

    @Before
    public void setUp() {
        run = new Schedule("lari", MONDAY_0630);
        run.durationMinutes = 60;
    }

    @Test
    public void calories_metTimesWeightTimesHours() {
        assertEquals(480, run.calories(60));
    }

    @Test
    public void calories_followIntensityAndDuration() {
        run.intensity = Schedule.INTENSITY_VIGOROUS;
        run.durationMinutes = 30;
        assertEquals(288, run.calories(60));
        run.intensity = Schedule.INTENSITY_LIGHT;
        assertEquals(192, run.calories(60));
    }

    @Test
    public void end_addsDuration() {
        assertEquals(LocalDateTime.of(2026, 12, 14, 7, 30), run.end());
        assertEquals("06:30 - 07:30", run.timeRangeText());
    }

    @Test
    public void nextOccurrence_nullWhenNotRepeating() {
        assertNull(run.nextOccurrence());
    }

    @Test
    public void nextOccurrence_nextDayInSameWeek() {
        run.repeatDays.add(DayOfWeek.MONDAY);
        run.repeatDays.add(DayOfWeek.THURSDAY);
        assertEquals(LocalDateTime.of(2026, 12, 17, 6, 30), run.nextOccurrence());
    }

    @Test
    public void nextOccurrence_wrapsToNextWeek() {
        run.repeatDays.add(DayOfWeek.MONDAY);
        assertEquals(LocalDateTime.of(2026, 12, 21, 6, 30), run.nextOccurrence());
    }

    @Test
    public void copyForNextOccurrence_keepsSettingsButNotDoneOrId() {
        run.id = 5;
        run.done = true;
        run.repeatDays.add(DayOfWeek.WEDNESDAY);
        run.location = "GOR";
        Schedule next = run.copyForNextOccurrence();
        assertEquals(0, next.id);
        assertEquals(false, next.done);
        assertEquals("GOR", next.location);
        assertEquals(60, next.durationMinutes);
        assertEquals(LocalDateTime.of(2026, 12, 16, 6, 30), next.start);
    }

    @Test
    public void repeatText_sortedMondayFirst() {
        run.repeatDays.add(DayOfWeek.SUNDAY);
        run.repeatDays.add(DayOfWeek.MONDAY);
        run.repeatDays.add(DayOfWeek.THURSDAY);
        assertEquals("Sen, Kam, Min", run.repeatText());
    }

    @Test
    public void toCalendarDay_mapsForAlarmClock() {
        assertEquals(Calendar.MONDAY, Intents.toCalendarDay(DayOfWeek.MONDAY));
        assertEquals(Calendar.SATURDAY, Intents.toCalendarDay(DayOfWeek.SATURDAY));
        assertEquals(Calendar.SUNDAY, Intents.toCalendarDay(DayOfWeek.SUNDAY));
    }
}
