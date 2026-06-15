package com.example.okaychat.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.okaychat.R;
import com.example.okaychat.adapters.AccountAdapter;
import com.example.okaychat.database.AppDatabaseHelper;
import com.example.okaychat.models.User;
import com.example.okaychat.utils.NotificationHelper;
import com.example.okaychat.utils.SessionManager;

public class LoginActivity extends AppCompatActivity implements AccountAdapter.AccountAction {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        NotificationHelper.createChannel(this);

        AppDatabaseHelper databaseHelper = new AppDatabaseHelper(this);
        RecyclerView recyclerView = findViewById(R.id.accountRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new AccountAdapter(databaseHelper.getUsers(), this));
    }

    @Override
    public void onAccountClicked(User user) {
        SessionManager.setCurrentUserId(this, user.getId());
        Intent intent = new Intent(this, ClosedChatsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
