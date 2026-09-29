package com.example.tp1;

// A "model" class: it represents ONE task and holds its data.
// We need it because a plain String can't remember whether a task is done.
public class Task {
    private String name;   // the task's text, e.g. "shower"
    private boolean done;  // true if the task is completed

    // Constructor: runs when we write "new Task("shower")".
    public Task(String name) {
        this.name = name;   // "this.name" is the field, "name" is the parameter
        this.done = false;  // every new task starts as not done
    }

    // Getters: let other classes READ the private fields.
    public String getName() { return name; }
    public boolean isDone() { return done; }

    // Setters: let other classes CHANGE the private fields.
    public void setName(String name) { this.name = name; }
    public void setDone(boolean done) { this.done = done; }

    // The ListView's ArrayAdapter calls toString() to decide what text to
    // show for each item. That's how a done task appears as "✔ shower".
    @Override
    public String toString() {
        return done ? "✔ " + name : name;
    }
}