package com.example.okaychat.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.okaychat.R;
import com.example.okaychat.database.AppDatabaseHelper;
import com.example.okaychat.models.User;
import com.example.okaychat.utils.NotificationHelper;

import java.util.Locale;

public class CallActivity extends AppCompatActivity {
    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_CURRENT_USER_ID = "extra_current_user_id";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private AppDatabaseHelper databaseHelper;
    private User user;
    private int currentUserId;
    private TextView statusText;
    private TextView timerText;
    private long connectedAt = 0L;
    private int elapsedSeconds = 0;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            elapsedSeconds++;
            timerText.setText(formatDuration(elapsedSeconds));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call);
        databaseHelper = new AppDatabaseHelper(this);
        currentUserId = getIntent().getIntExtra(EXTRA_CURRENT_USER_ID, 1);
        user = databaseHelper.getUser(getIntent().getIntExtra(EXTRA_USER_ID, 1));
        if (user == null) {
            finish();
            return;
        }

        bindViews();
        NotificationHelper.show(this, "NakiChats", "Calling " + user.getName());
        handler.postDelayed(() -> statusText.setText("Ringing..."), 3000);
        handler.postDelayed(this::connectCall, 6000);
    }

    private void bindViews() {
        TextView avatarInitial = findViewById(R.id.avatarInitial);
        TextView nameText = findViewById(R.id.nameText);
        Button endButton = findViewById(R.id.endCallButton);
        statusText = findViewById(R.id.statusText);
        timerText = findViewById(R.id.timerText);

        avatarInitial.setText(user.getName().substring(0, 1));
        nameText.setText(user.getName());
        statusText.setText("Calling...");
        timerText.setText("00:00");
        endButton.setOnClickListener(v -> endCall());
    }

    private void connectCall() {
        statusText.setText("Connected");
        if (connectedAt > 0L) {
            return;
        }
        connectedAt = System.currentTimeMillis();
        elapsedSeconds = 0;
        timerText.setText("00:00");
        handler.removeCallbacks(timerRunnable);
        handler.postDelayed(timerRunnable, 1000);
        NotificationHelper.show(this, "NakiChats", "Call connected with " + user.getName());
    }

    private void endCall() {
        handler.removeCallbacksAndMessages(null);
        if (connectedAt > 0L) {
            databaseHelper.addCallLog(currentUserId, user.getId(), connectedAt, elapsedSeconds);
        }
        NotificationHelper.show(this, "NakiChats", "Call ended with " + user.getName());
        finish();
    }

    private String formatDuration(int totalSeconds) {
        return String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    @Override
    public void onBackPressed() {
        endCall();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
