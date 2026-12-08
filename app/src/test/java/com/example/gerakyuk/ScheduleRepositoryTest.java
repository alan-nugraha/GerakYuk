package com.example.gerakyuk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RunWith(JUnit4.class)
public class ScheduleRepositoryTest {
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);
    private ScheduleRepository repo;

    @Before
    public void setUp() {
        repo = new ScheduleRepository();
    }

    @After
    public void tearDown() {
        repo = null;
    }

    private Schedule add(String exercise, LocalDateTime start, int minutes, boolean done) {
        Schedule s = new Schedule(exercise, start);
        s.durationMinutes = minutes;
        s.done = done;
        return repo.save(s);
    }

    @Test
    public void save_assignsIdsAndUpdatesExisting() {
        Schedule a = add("lari", WEDNESDAY.atTime(6, 0), 30, false);
        Schedule b = add("yoga", WEDNESDAY.atTime(7, 0), 30, false);
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());

        Schedule edited = new Schedule("renang", WEDNESDAY.atTime(8, 0));
        edited.id = a.getId();
        repo.save(edited);
        assertEquals("renang", repo.find(1).exerciseId);
        assertEquals(2, repo.list(ScheduleRepository.FILTER_ALL).size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void save_unknownIdThrows() {
        Schedule ghost = new Schedule("lari", WEDNESDAY.atTime(6, 0));
        ghost.id = 99;
        repo.save(ghost);
    }

    @Test
    public void list_filtersAndSorts() {
        add("lari", WEDNESDAY.atTime(9, 0), 30, false);
        add("yoga", WEDNESDAY.atTime(6, 0), 30, false);
        add("gym", WEDNESDAY.minusDays(2).atTime(6, 0), 30, true);
        add("renang", WEDNESDAY.minusDays(1).atTime(6, 0), 30, true);

        List<Schedule> upcoming = repo.list(ScheduleRepository.FILTER_UPCOMING);
        assertEquals("yoga", upcoming.get(0).exerciseId);
        assertEquals(2, upcoming.size());

        List<Schedule> done = repo.list(ScheduleRepository.FILTER_DONE);
        assertEquals("renang", done.get(0).exerciseId);
        assertEquals(2, done.size());

        assertEquals(4, repo.list(ScheduleRepository.FILTER_ALL).size());
    }

    @Test
    public void setDone_repeatingCreatesNextOccurrenceOnce() {
        Schedule s = new Schedule("lari", LocalDateTime.of(2026, 12, 14, 6, 30));
        s.repeatDays.add(DayOfWeek.MONDAY);
        s.repeatDays.add(DayOfWeek.THURSDAY);
        repo.save(s);

        Schedule next = repo.setDone(s.getId(), true);
        assertNotNull(next);
        assertEquals(LocalDateTime.of(2026, 12, 17, 6, 30), next.start);
        assertFalse(next.done);

        repo.setDone(s.getId(), false);
        assertNull(repo.setDone(s.getId(), true));
        assertEquals(2, repo.list(ScheduleRepository.FILTER_ALL).size());
    }

    @Test
    public void setDone_oneOffDoesNotCreateNext() {
        Schedule s = add("lari", WEDNESDAY.atTime(6, 0), 30, false);
        assertNull(repo.setDone(s.getId(), true));
        assertTrue(repo.find(s.getId()).done);
        assertNull(repo.setDone(42, true));
    }

    @Test
    public void weeklyMinutes_countsOnlyDoneInSameMondayToSundayWeek() {
        add("lari", LocalDateTime.of(2026, 12, 14, 6, 0), 30, true);
        add("yoga", LocalDateTime.of(2026, 12, 20, 20, 0), 45, true);
        add("gym", LocalDateTime.of(2026, 12, 13, 6, 0), 60, true);
        add("renang", LocalDateTime.of(2026, 12, 21, 6, 0), 60, true);
        add("futsal", LocalDateTime.of(2026, 12, 16, 6, 0), 90, false);
        assertEquals(75, repo.weeklyMinutes(WEDNESDAY));
    }

    @Test
    public void weeklyPercent_cappedAt100() {
        assertEquals(0, ScheduleRepository.weeklyPercent(0));
        assertEquals(50, ScheduleRepository.weeklyPercent(75));
        assertEquals(100, ScheduleRepository.weeklyPercent(150));
        assertEquals(100, ScheduleRepository.weeklyPercent(400));
    }

    @Test
    public void clearDone_removesOnlyDone() {
        add("lari", WEDNESDAY.atTime(6, 0), 30, true);
        add("yoga", WEDNESDAY.atTime(7, 0), 30, false);
        assertEquals(1, repo.clearDone());
        assertEquals(1, repo.list(ScheduleRepository.FILTER_ALL).size());
    }

    @Test
    public void remove_byId() {
        Schedule s = add("lari", WEDNESDAY.atTime(6, 0), 30, false);
        assertTrue(repo.remove(s.getId()));
        assertFalse(repo.remove(s.getId()));
    }

    @Test
    public void setWeight_rejectsOutOfRange() {
        assertTrue(repo.setWeight(72.5));
        assertEquals(72.5, repo.getWeight(), 0.001);
        assertFalse(repo.setWeight(10));
        assertFalse(repo.setWeight(500));
        assertFalse(repo.setWeight(Double.NaN));
        assertEquals(72.5, repo.getWeight(), 0.001);
    }
}
