
package com.herspace.model;

import java.time.LocalDate;

public class Workout {

    private String name;
    private String type;
    private int duration;
    private LocalDate date;
    private boolean completed;

    // Constructor
    public Workout(String name, String type,
                   int duration, LocalDate date) {

        this.name = name;
        this.type = type;
        this.duration = duration;
        this.date = date;
        this.completed = false;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getDuration() {
        return duration;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getStatus() {
        return completed ? "Completed" : "Pending";
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
