package com.example.pbv2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pbv2.R;
import com.google.firebase.database.DataSnapshot;
import java.util.ArrayList;
import java.util.List;

public class QuickMessageAdapter extends RecyclerView.Adapter<QuickMessageAdapter.MessageViewHolder> {

    private List<DataSnapshot> messages = new ArrayList<>();
    private OnDeleteClickListener onDeleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(String key);
    }

    public QuickMessageAdapter(OnDeleteClickListener listener) {
        this.onDeleteClickListener = listener;
    }

    public void setMessages(List<DataSnapshot> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quick_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        DataSnapshot snapshot = messages.get(position);
        String key = snapshot.getKey();
        String message = snapshot.getValue(String.class);

        holder.messageText.setText(message);
        holder.deleteButton.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(key);
            }
        });
    }

    @Override public int getItemCount() { return messages.size(); }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        ImageButton deleteButton;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.tv_quick_message);
            deleteButton = itemView.findViewById(R.id.btn_delete_quick_message);
        }
    }
}