package com.example.gerakyuk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.HashSet;
import java.util.Set;

@RunWith(JUnit4.class)
public class ExerciseTest {
    @Test
    public void find_knownAndUnknown() {
        assertEquals("Lari", Exercise.find("lari").name);
        assertNull(Exercise.find("catur"));
        assertNull(Exercise.find(null));
    }

    @Test
    public void catalog_idsUniqueAndMetPositive() {
        Set<String> ids = new HashSet<>();
        for (Exercise e : Exercise.CATALOG) {
            assertTrue("id dobel: " + e.id, ids.add(e.id));
            assertTrue(e.met > 0);
        }
        assertEquals(8, ids.size());
    }
}
