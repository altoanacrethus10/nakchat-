package com.example.okaychat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.okaychat.models.Message;
import com.example.okaychat.models.User;

import java.util.ArrayList;
import java.util.List;

public class AppDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "nakichats.db";
    private static final int DB_VERSION = 1;

    public AppDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY, name TEXT NOT NULL, status TEXT NOT NULL)");
        db.execSQL("CREATE TABLE messages (id INTEGER PRIMARY KEY AUTOINCREMENT, sender_id INTEGER NOT NULL, receiver_id INTEGER NOT NULL, body TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE call_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, caller_id INTEGER NOT NULL, receiver_id INTEGER NOT NULL, started_at INTEGER NOT NULL, duration_seconds INTEGER NOT NULL)");
        seedUsers(db);
        seedMessages(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS call_logs");
        db.execSQL("DROP TABLE IF EXISTS messages");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    private void seedUsers(SQLiteDatabase db) {
        insertUser(db, 1, "Daniel", "Using NakiChats");
        insertUser(db, 2, "Amina", "Online now");
        insertUser(db, 3, "Kelvin", "Available");
        insertUser(db, 4, "John", "Last seen recently");
        insertUser(db, 5, "Neema", "Available");
    }

    private void insertUser(SQLiteDatabase db, int id, String name, String status) {
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("name", name);
        values.put("status", status);
        db.insert("users", null, values);
    }

    private void seedMessages(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        insertMessage(db, 2, 1, "Hey Daniel, are you around?", now - 240000);
        insertMessage(db, 3, 1, "I sent the notes.", now - 180000);
        insertMessage(db, 4, 1, "Let's talk after class.", now - 120000);
        insertMessage(db, 5, 1, "NakiChats looks clean.", now - 60000);
    }

    public List<User> getUsers() {
        List<User> users = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query("users", null, null, null, null, null, "name ASC");
        try {
            while (cursor.moveToNext()) {
                users.add(new User(cursor.getInt(0), cursor.getString(1), cursor.getString(2)));
            }
        } finally {
            cursor.close();
        }
        return users;
    }

    public List<User> getChatUsers(int currentUserId) {
        List<User> users = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query("users", null, "id<>?", new String[]{String.valueOf(currentUserId)}, null, null, "name ASC");
        try {
            while (cursor.moveToNext()) {
                users.add(new User(cursor.getInt(0), cursor.getString(1), cursor.getString(2)));
            }
        } finally {
            cursor.close();
        }
        return users;
    }

    public User getUser(int id) {
        Cursor cursor = getReadableDatabase().query("users", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return new User(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Message> getMessagesForChat(int currentUserId, int otherUserId) {
        List<Message> messages = new ArrayList<>();
        String selection = "(sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?)";
        String[] args = {
                String.valueOf(currentUserId),
                String.valueOf(otherUserId),
                String.valueOf(otherUserId),
                String.valueOf(currentUserId)
        };
        Cursor cursor = getReadableDatabase().query("messages", null, selection, args, null, null, "created_at ASC");
        try {
            while (cursor.moveToNext()) {
                messages.add(readMessage(cursor, currentUserId));
            }
        } finally {
            cursor.close();
        }
        return messages;
    }

    public Message getLastMessageForChat(int currentUserId, int otherUserId) {
        String selection = "(sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?)";
        String[] args = {
                String.valueOf(currentUserId),
                String.valueOf(otherUserId),
                String.valueOf(otherUserId),
                String.valueOf(currentUserId)
        };
        Cursor cursor = getReadableDatabase().query("messages", null, selection, args, null, null, "created_at DESC", "1");
        try {
            if (cursor.moveToFirst()) {
                return readMessage(cursor, currentUserId);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public Message addMessage(int senderId, int receiverId, String body, int currentUserId) {
        long createdAt = System.currentTimeMillis();
        long id = insertMessage(getWritableDatabase(), senderId, receiverId, body, createdAt);
        return new Message((int) id, senderId, receiverId, body, senderId == currentUserId, createdAt);
    }

    private long insertMessage(SQLiteDatabase db, int senderId, int receiverId, String body, long createdAt) {
        ContentValues values = new ContentValues();
        values.put("sender_id", senderId);
        values.put("receiver_id", receiverId);
        values.put("body", body);
        values.put("created_at", createdAt);
        return db.insert("messages", null, values);
    }

    public void addCallLog(int callerId, int receiverId, long startedAt, int durationSeconds) {
        ContentValues values = new ContentValues();
        values.put("caller_id", callerId);
        values.put("receiver_id", receiverId);
        values.put("started_at", startedAt);
        values.put("duration_seconds", durationSeconds);
        getWritableDatabase().insert("call_logs", null, values);
    }

    private Message readMessage(Cursor cursor, int currentUserId) {
        int senderId = cursor.getInt(cursor.getColumnIndexOrThrow("sender_id"));
        int receiverId = cursor.getInt(cursor.getColumnIndexOrThrow("receiver_id"));
        return new Message(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                senderId,
                receiverId,
                cursor.getString(cursor.getColumnIndexOrThrow("body")),
                senderId == currentUserId,
                cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
        );
    }
}
