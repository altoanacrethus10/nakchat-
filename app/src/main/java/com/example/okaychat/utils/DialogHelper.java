package com.example.okaychat.utils;

import android.app.Activity;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;

import com.example.okaychat.activities.CallActivity;
import com.example.okaychat.models.User;
import com.example.okaychat.utils.SessionManager;

public class DialogHelper {
    public static void showCallDialog(Activity activity, User user) {
        new AlertDialog.Builder(activity)
                .setTitle("Make Call")
                .setMessage("Do you want to call " + user.getName() + "?")
                .setPositiveButton("Call", (dialog, which) -> {
                    Intent intent = new Intent(activity, CallActivity.class);
                    intent.putExtra(CallActivity.EXTRA_USER_ID, user.getId());
                    intent.putExtra(CallActivity.EXTRA_CURRENT_USER_ID, SessionManager.getCurrentUserId(activity));
                    activity.startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
