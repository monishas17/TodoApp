package com.example.todoappp;

public class Task {

    private String title;
    private boolean isCompleted;
    public Task(String title) {
        this.title = title;
        this.isCompleted = false;
    }


    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return isCompleted;
    }


    public void setTitle(String title) {
        this.title = title;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
