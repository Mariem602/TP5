package com.example.tp1;

import java.util.ArrayList;

// A shared "storage" class. The list is STATIC, so it belongs to the class
// itself, not to any object. Every activity can reach the same list with
// TaskStore.tasks. This is how all screens share the same data.
// Limitation: it lives in memory only, so it's erased when the app closes.
public class TaskStore {
    public static ArrayList<Task> tasks = new ArrayList<>();
}