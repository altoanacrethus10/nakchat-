package com.example.okaychat.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.okaychat.R;
import com.example.okaychat.adapters.ChatListAdapter;
import com.example.okaychat.database.AppDatabaseHelper;
import com.example.okaychat.models.Message;
import com.example.okaychat.models.User;
import com.example.okaychat.utils.DialogHelper;
import com.example.okaychat.utils.NotificationHelper;
import com.example.okaychat.utils.SessionManager;

import java.util.List;

public class ClosedChatsActivity extends AppCompatActivity implements ChatListAdapter.ChatActions {
    private AppDatabaseHelper databaseHelper;
    private ChatListAdapter adapter;
    private int currentUserId;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_closed_chats);
        databaseHelper = new AppDatabaseHelper(this);
        currentUserId = SessionManager.getCurrentUserId(this);
        NotificationHelper.createChannel(this);
        requestNotificationPermission();

        User current = databaseHelper.getUser(currentUserId);
        TextView currentUser = findViewById(R.id.currentUserText);
        currentUser.setText("Logged in as: " + (current == null ? "Unknown" : current.getName()));
        Button switchAccountButton = findViewById(R.id.switchAccountButton);
        switchAccountButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        RecyclerView recyclerView = findViewById(R.id.chatRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<User> users = databaseHelper.getChatUsers(currentUserId);
        adapter = new ChatListAdapter(users, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onChatClicked(User user) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_USER_ID, user.getId());
        intent.putExtra(ChatActivity.EXTRA_CURRENT_USER_ID, currentUserId);
        startActivity(intent);
    }

    @Override
    public void onCallClicked(User user) {
        DialogHelper.showCallDialog(this, user);
    }

    @Override
    public Message getLastMessage(User user) {
        return databaseHelper.getLastMessageForChat(currentUserId, user.getId());
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
