package com.example.pbv2;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PerumahanAdapter extends RecyclerView.Adapter<PerumahanAdapter.PerumahanViewHolder> {

    private List<Perumahan> perumahanList;

    public PerumahanAdapter(List<Perumahan> perumahanList) {
        this.perumahanList = perumahanList;
    }

    @NonNull
    @Override
    public PerumahanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_perumahan, parent, false);
        return new PerumahanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PerumahanViewHolder holder, int position) {
        Perumahan perumahan = perumahanList.get(position);
        holder.tvNamaPerumahan.setText(perumahan.getNama());
        holder.tvKontak.setText("Kontak: " + perumahan.getKontak());
        holder.tvLokasi.setText("Lokasi: " + perumahan.getLokasi());

        // Listener untuk tombol Lihat Detail
        holder.btnLihatDetail.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MonitorDetailActivity.class);
            intent.putExtra("PERUMAHAN_KEY", perumahan.getKey());
            intent.putExtra("PERUMAHAN_NAMA", perumahan.getNama());
            v.getContext().startActivity(intent);
        });

        // Listener untuk tombol Hapus
        holder.btnHapus.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Apakah Anda yakin ingin menghapus data perumahan '" + perumahan.getNama() + "'?")
                    .setPositiveButton("Hapus", (dialog, which) -> hapusDataPerumahan(perumahan.getKey(), v.getContext()))
                    .setNegativeButton("Batal", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        });

        // Listener untuk tombol Edit
        holder.btnEdit.setOnClickListener(v -> {
            showEditDialog(perumahan, v.getContext());
        });
    }

    @Override
    public int getItemCount() {
        return perumahanList.size();
    }

    public void filterList(List<Perumahan> filteredList) {
        perumahanList = filteredList;
        notifyDataSetChanged();
    }

    // --- HELPER METHODS ---

    private void showEditDialog(Perumahan perumahan, Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_edit_perumahan, null);
        builder.setView(dialogView);
        builder.setTitle("Edit Data Perumahan");

        final EditText etNama = dialogView.findViewById(R.id.et_edit_nama_popup);
        final EditText etKontak = dialogView.findViewById(R.id.et_edit_kontak_popup);
        final EditText etLokasi = dialogView.findViewById(R.id.et_edit_lokasi_popup);

        etNama.setText(perumahan.getNama());
        etKontak.setText(perumahan.getKontak());
        etLokasi.setText(perumahan.getLokasi());

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String namaBaru = etNama.getText().toString().trim();
            String kontakBaru = etKontak.getText().toString().trim();
            String lokasiBaru = etLokasi.getText().toString().trim();

            if (namaBaru.isEmpty() || kontakBaru.isEmpty() || lokasiBaru.isEmpty()) {
                Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            updateDataPerumahan(perumahan.getKey(), namaBaru, kontakBaru, lokasiBaru, context);
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void updateDataPerumahan(String key, String nama, String kontak, String lokasi, Context context) {
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("perumahan").child(key).child("info");
        Map<String, Object> updates = new HashMap<>();
        updates.put("nama", nama);
        updates.put("kontak", kontak);
        updates.put("lokasi", lokasi);

        dbRef.updateChildren(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DatabaseReference daftarRef = FirebaseDatabase.getInstance().getReference("daftar_perumahan").child(key);
                daftarRef.setValue(nama);
                Toast.makeText(context, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Gagal memperbarui data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void hapusDataPerumahan(String perumahanKey, Context context) {
        DatabaseReference perumahanRef = FirebaseDatabase.getInstance().getReference("perumahan").child(perumahanKey);
        perumahanRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DatabaseReference daftarPerumahanRef = FirebaseDatabase.getInstance().getReference("daftar_perumahan").child(perumahanKey);
                daftarPerumahanRef.removeValue();
                Toast.makeText(context, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Gagal menghapus data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class PerumahanViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaPerumahan, tvKontak, tvLokasi;
        Button btnEdit, btnHapus, btnLihatDetail;

        public PerumahanViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaPerumahan = itemView.findViewById(R.id.tv_nama_perumahan);
            tvKontak = itemView.findViewById(R.id.tv_kontak);
            tvLokasi = itemView.findViewById(R.id.tv_lokasi);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnHapus = itemView.findViewById(R.id.btn_hapus);
            btnLihatDetail = itemView.findViewById(R.id.btn_lihat_detail);
        }
    }

}