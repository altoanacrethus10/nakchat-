package com.example.okaychat.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.okaychat.R;
import com.example.okaychat.adapters.MessageAdapter;
import com.example.okaychat.database.AppDatabaseHelper;
import com.example.okaychat.models.Message;
import com.example.okaychat.models.User;
import com.example.okaychat.utils.DialogHelper;
import com.example.okaychat.utils.NotificationHelper;
import com.example.okaychat.utils.SessionManager;

public class ChatActivity extends AppCompatActivity {
    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_CURRENT_USER_ID = "extra_current_user_id";

    private AppDatabaseHelper databaseHelper;
    private User user;
    private int currentUserId;
    private MessageAdapter adapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        databaseHelper = new AppDatabaseHelper(this);
        currentUserId = getIntent().getIntExtra(EXTRA_CURRENT_USER_ID, SessionManager.getCurrentUserId(this));
        user = databaseHelper.getUser(getIntent().getIntExtra(EXTRA_USER_ID, 1));
        if (user == null) {
            finish();
            return;
        }

        bindHeader();
        setupMessages();
        setupComposer();
    }

    private void bindHeader() {
        ImageButton backButton = findViewById(R.id.backButton);
        ImageButton callButton = findViewById(R.id.callButton);
        TextView avatarInitial = findViewById(R.id.avatarInitial);
        TextView name = findViewById(R.id.nameText);
        TextView status = findViewById(R.id.statusText);

        avatarInitial.setText(user.getName().substring(0, 1));
        name.setText(user.getName());
        status.setText(user.getStatus());
        backButton.setOnClickListener(v -> finish());
        callButton.setOnClickListener(v -> DialogHelper.showCallDialog(this, user));
    }

    private void setupMessages() {
        recyclerView = findViewById(R.id.messageRecyclerView);
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setStackFromEnd(true);
        recyclerView.setLayoutManager(manager);
        adapter = new MessageAdapter(databaseHelper.getMessagesForChat(currentUserId, user.getId()));
        recyclerView.setAdapter(adapter);
    }

    private void setupComposer() {
        EditText input = findViewById(R.id.messageInput);
        ImageButton sendButton = findViewById(R.id.sendButton);
        sendButton.setOnClickListener(v -> {
            String body = input.getText().toString().trim();
            if (TextUtils.isEmpty(body)) {
                return;
            }
            Message sent = databaseHelper.addMessage(currentUserId, user.getId(), body, currentUserId);
            adapter.addMessage(sent);
            scrollToBottom();
            input.setText("");
            NotificationHelper.show(this, "NakiChats", "New message sent to " + user.getName());
        });
    }

    private void scrollToBottom() {
        recyclerView.post(() -> recyclerView.smoothScrollToPosition(Math.max(0, adapter.getItemCount() - 1)));
    }

}
