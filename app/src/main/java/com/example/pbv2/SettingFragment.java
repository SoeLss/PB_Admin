package com.example.pbv2; // Sesuaikan package Anda

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SettingFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting, container, false);

        MaterialButton btnLogout = view.findViewById(R.id.setting_btn_logout);
        TextView tvAppVersion = view.findViewById(R.id.tv_app_version);

        // --- Logika untuk Tombol Logout ---
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Konfirmasi Logout")
                    .setMessage("Apakah Anda yakin ingin keluar?")
                    .setPositiveButton("Logout", (dialog, which) -> logout())
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // --- Logika untuk Quick Message ---
        view.findViewById(R.id.setting_quick_message).setOnClickListener(v -> {
            showQuickMessageDialog();
        });

        // --- Logika untuk Opsi Lainnya (Contoh) ---
        view.findViewById(R.id.setting_edit_profil).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Fitur Edit Profil diklik", Toast.LENGTH_SHORT).show();
            // TODO: Buka dialog/activity untuk edit profil
        });

        // Menampilkan versi aplikasi secara dinamis
        try {
            String versionName = getActivity().getPackageManager()
                    .getPackageInfo(getActivity().getPackageName(), 0).versionName;
            tvAppVersion.setText("Versi " + versionName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return view;
    }

    /**
     * Menampilkan popup dialog untuk mengelola Quick Messages.
     */
    private void showQuickMessageDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_quick_message, null);
        builder.setView(dialogView);
        builder.setTitle("Kelola Pesan Cepat");

        RecyclerView recyclerView = dialogView.findViewById(R.id.recycler_view_quick_message);
        TextInputEditText etNewMessage = dialogView.findViewById(R.id.et_new_quick_message);
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("global_quick_messages");

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        QuickMessageAdapter adapter = new QuickMessageAdapter(key -> {
            // Logika untuk menghapus pesan
            new AlertDialog.Builder(getContext())
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Yakin ingin menghapus pesan ini?")
                    .setPositiveButton("Hapus", (d, w) -> dbRef.child(key).removeValue())
                    .setNegativeButton("Batal", null)
                    .show();
        });
        recyclerView.setAdapter(adapter);

        // Ambil data dari Firebase
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<DataSnapshot> messages = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    messages.add(data);
                }
                adapter.setMessages(messages);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat pesan.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setPositiveButton("Tambah", (dialog, which) -> {
            String newMessage = etNewMessage.getText().toString().trim();
            if (!newMessage.isEmpty()) {
                dbRef.push().setValue(newMessage); // Logika tambah pesan baru
            } else {
                Toast.makeText(getContext(), "Pesan tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Tutup", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    /**
     * Fungsi untuk logout.
     */
    private void logout() {
        if (getContext() == null) return;

        SharedPreferences settings = getContext().getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean(MainActivity.IS_LOGGED_IN, false);
        editor.apply();

        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}