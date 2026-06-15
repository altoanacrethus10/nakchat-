package com.example.okaychat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.okaychat.R;
import com.example.okaychat.models.User;

import java.util.List;

public class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.AccountViewHolder> {
    public interface AccountAction {
        void onAccountClicked(User user);
    }

    private final List<User> users;
    private final AccountAction action;

    public AccountAdapter(List<User> users, AccountAction action) {
        this.users = users;
        this.action = action;
    }

    @NonNull
    @Override
    public AccountViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account, parent, false);
        return new AccountViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountViewHolder holder, int position) {
        User user = users.get(position);
        holder.avatarInitial.setText(user.getName().substring(0, 1));
        holder.name.setText(user.getName());
        holder.status.setText(user.getStatus());
        holder.itemView.setOnClickListener(v -> action.onAccountClicked(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class AccountViewHolder extends RecyclerView.ViewHolder {
        final TextView avatarInitial;
        final TextView name;
        final TextView status;

        AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarInitial = itemView.findViewById(R.id.avatarInitial);
            name = itemView.findViewById(R.id.nameText);
            status = itemView.findViewById(R.id.statusText);
        }
    }
}
