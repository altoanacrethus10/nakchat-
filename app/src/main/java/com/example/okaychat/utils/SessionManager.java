package com.example.okaychat.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS_NAME = "nakichats_session";
    private static final String KEY_CURRENT_USER_ID = "current_user_id";

    public static int getCurrentUserId(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return preferences.getInt(KEY_CURRENT_USER_ID, 1);
    }

    public static void setCurrentUserId(Context context, int userId) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_CURRENT_USER_ID, userId)
                .apply();
    }
}
