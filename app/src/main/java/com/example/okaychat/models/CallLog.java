package com.example.okaychat.models;

public class CallLog {
    private final int id;
    private final int userId;
    private final long startedAt;
    private final int durationSeconds;

    public CallLog(int id, int userId, long startedAt, int durationSeconds) {
        this.id = id;
        this.userId = userId;
        this.startedAt = startedAt;
        this.durationSeconds = durationSeconds;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public long getStartedAt() {
        return startedAt;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
