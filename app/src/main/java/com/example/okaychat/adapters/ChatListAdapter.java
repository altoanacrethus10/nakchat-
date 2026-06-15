package com.example.okaychat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.okaychat.R;
import com.example.okaychat.models.Message;
import com.example.okaychat.models.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatViewHolder> {
    public interface ChatActions {
        void onChatClicked(User user);

        void onCallClicked(User user);

        Message getLastMessage(User user);
    }

    private final List<User> users;
    private final ChatActions actions;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public ChatListAdapter(List<User> users, ChatActions actions) {
        this.users = users;
        this.actions = actions;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        User user = users.get(position);
        Message lastMessage = actions.getLastMessage(user);
        holder.avatarInitial.setText(user.getName().substring(0, 1));
        holder.name.setText(user.getName());
        holder.lastMessage.setText(lastMessage == null ? "Start a NakiChats conversation" : lastMessage.getBody());
        holder.time.setText(lastMessage == null ? "Now" : timeFormat.format(new Date(lastMessage.getCreatedAt())));
        holder.itemView.setOnClickListener(v -> actions.onChatClicked(user));
        holder.callButton.setOnClickListener(v -> actions.onCallClicked(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final TextView avatarInitial;
        final TextView name;
        final TextView lastMessage;
        final TextView time;
        final ImageButton callButton;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarInitial = itemView.findViewById(R.id.avatarInitial);
            name = itemView.findViewById(R.id.nameText);
            lastMessage = itemView.findViewById(R.id.lastMessageText);
            time = itemView.findViewById(R.id.timeText);
            callButton = itemView.findViewById(R.id.callButton);
        }
    }
}
