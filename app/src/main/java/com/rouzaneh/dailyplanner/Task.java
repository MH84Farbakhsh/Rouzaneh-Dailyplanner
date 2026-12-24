package com.rouzaneh.dailyplanner;

public class Task {

    private long id;
    private String title;
    private String description;
    private String date;
    private String time;
    private boolean done;

    public Task() {
        this.id = -1;
        this.title = "";
        this.description = "";
        this.date = "";
        this.time = "";
        this.done = false;
    }

    public Task(
            long id,
            String title,
            String description,
            String date,
            String time,
            boolean done
    ) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
        this.date = date == null ? "" : date;
        this.time = time == null ? "" : time;
        this.done = done;
    }

    public Task(
            String title,
            String description,
            String date,
            String time,
            boolean done
    ) {
        this(-1, title, description, date, time, done);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    /**
     * تاریخ به شکل ISO ذخیره می‌شود؛ برای مثال: 2026-12-24
     */
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date == null ? "" : date;
    }

    /**
     * ساعت با قالب ۲۴ساعته ذخیره می‌شود؛ برای مثال: 14:30
     */
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time == null ? "" : time;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}