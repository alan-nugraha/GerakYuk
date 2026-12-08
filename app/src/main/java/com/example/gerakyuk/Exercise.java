package com.example.gerakyuk;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Exercise {
    public static final List<Exercise> CATALOG = Collections.unmodifiableList(Arrays.asList(
            new Exercise("lari", "Lari", 8.0, "Jogging santai sampai lari tempo", "taman jogging"),
            new Exercise("jalan", "Jalan cepat", 4.3, "Cocok untuk pemula dan sela kuliah", "taman"),
            new Exercise("sepeda", "Bersepeda", 6.8, "Gowes keliling kompleks atau kampus", "jalur sepeda"),
            new Exercise("renang", "Renang", 6.0, "Latihan seluruh tubuh, ramah sendi", "kolam renang"),
            new Exercise("gym", "Latihan beban", 5.0, "Gym atau bodyweight di rumah", "gym"),
            new Exercise("yoga", "Yoga", 2.5, "Kelenturan dan pernapasan", "studio yoga"),
            new Exercise("futsal", "Futsal", 7.0, "Main bareng teman sekelas", "lapangan futsal"),
            new Exercise("badminton", "Badminton", 5.5, "Tunggal atau ganda", "GOR badminton")));

    public final String id;
    public final String name;
    public final double met;
    public final String description;
    public final String placeQuery;

    Exercise(String id, String name, double met, String description, String placeQuery) {
        this.id = id;
        this.name = name;
        this.met = met;
        this.description = description;
        this.placeQuery = placeQuery;
    }

    public static Exercise find(String id) {
        for (Exercise exercise : CATALOG) {
            if (exercise.id.equals(id)) return exercise;
        }
        return null;
    }
}
