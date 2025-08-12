package com.example.pbv2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private List<User> userList;

    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }

    @NonNull @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.name.setText((position + 1) + ". " + user.name.toUpperCase());
        holder.houseNumber.setText("No. Rumah: " + (user.houseNumber != null && !user.houseNumber.isEmpty() ? user.houseNumber : "-"));
        holder.phone.setText("No. HP: " + (user.phoneNumber != null && !user.phoneNumber.isEmpty() ? user.phoneNumber : "-"));
        holder.password.setText("Password: " + user.password);
        holder.role.setText("Role: " + user.role);
        holder.perumahan.setText("Perumahan: " + user.perumahanName);
    }

    @Override public int getItemCount() { return userList.size(); }

    public void filterList(List<User> filteredList) {
        userList = filteredList;
        notifyDataSetChanged();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView name, houseNumber, phone, password, role, perumahan;
        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_user_name);
            houseNumber = itemView.findViewById(R.id.tv_user_house_number);
            phone = itemView.findViewById(R.id.tv_user_phone);
            password = itemView.findViewById(R.id.tv_user_password);
            role = itemView.findViewById(R.id.tv_user_role);
            perumahan = itemView.findViewById(R.id.tv_user_perumahan);
        }
    }
}