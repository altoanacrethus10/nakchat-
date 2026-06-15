package com.example.okaychat.models;

public class Message {
    private final int id;
    private final int senderId;
    private final int receiverId;
    private final String body;
    private final boolean sentByCurrentUser;
    private final long createdAt;

    public Message(int id, int senderId, int receiverId, String body, boolean sentByCurrentUser, long createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.body = body;
        this.sentByCurrentUser = sentByCurrentUser;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getSenderId() {
        return senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public String getBody() {
        return body;
    }

    public boolean isSentByCurrentUser() {
        return sentByCurrentUser;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
