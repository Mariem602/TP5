package com.example.tp1;

// A "model" class: it represents ONE task and holds its data.
// We need it because a plain String can't remember whether a task is done.
public class Task {

    // Priority levels (NEW). Stored as ints so they are easy to send in an Intent.
    public static final int LOW = 0;
    public static final int NORMAL = 1;
    public static final int HIGH = 2;

    private String name;   // the task's text, e.g. "shower"
    private boolean done;  // true if the task is completed
    private int priority;  // NEW: LOW, NORMAL or HIGH

    // Constructor: runs when we write "new Task("shower")".
    public Task(String name) {
        this.name = name;   // "this.name" is the field, "name" is the parameter
        this.done = false;  // every new task starts as not done
        this.priority = NORMAL; // NEW: every new task starts as normal priority
    }

    // Getters: let other classes READ the private fields.
    public String getName() { return name; }
    public boolean isDone() { return done; }
    public int getPriority() { return priority; }

    // Setters: let other classes CHANGE the private fields.
    public void setName(String name) { this.name = name; }
    public void setDone(boolean done) { this.done = done; }
    public void setPriority(int priority) { this.priority = priority; }

    // NEW: human-readable priority, used on the detail screen.
    public String getPriorityLabel() {
        switch (priority) {
            case LOW:  return "Low";
            case HIGH: return "High";
            default:   return "Normal";
        }
    }

    // The ListView's ArrayAdapter calls toString() to decide what text to
    // show for each item. A done task appears as "✔ shower", and a
    // non-normal priority adds a tag, e.g. "[High] shower".
    @Override
    public String toString() {
        String tag = "";
        if (priority == HIGH) tag = "[High] ";
        else if (priority == LOW) tag = "[Low] ";
        return (done ? "✔ " : "") + tag + name;
    }
}