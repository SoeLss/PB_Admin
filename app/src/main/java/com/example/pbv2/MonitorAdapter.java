package com.example.pbv2;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MonitorAdapter extends RecyclerView.Adapter<MonitorAdapter.MonitorViewHolder> {
    private List<Monitor> monitorList;
    private Context context;

    public MonitorAdapter(List<Monitor> monitorList, Context context) {
        this.monitorList = monitorList;
        this.context = context;
    }

    @NonNull @Override
    public MonitorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_monitor, parent, false);
        return new MonitorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MonitorViewHolder holder, int position) {
        Monitor monitor = monitorList.get(position);
        holder.nama.setText(monitor.name);
        holder.noRumah.setText(monitor.houseNumber);
        holder.pesan.setText(monitor.message.isEmpty() ? "-" : monitor.message);
        holder.waktu.setText(monitor.time);

        // Atur Prioritas
        holder.prioritas.setText(monitor.priority);
        if ("Darurat".equals(monitor.priority)) {
            holder.prioritas.setBackgroundResource(R.drawable.bg_chip_darurat);
        } else if ("Penting".equals(monitor.priority)) {
            holder.prioritas.setBackgroundResource(R.drawable.bg_chip_penting);
        } else {
            holder.prioritas.setBackgroundResource(R.drawable.bg_chip_biasa);
        }

        // Atur Status
        holder.status.setText(monitor.status);
        if ("Proses".equals(monitor.status)) {
            holder.status.setBackgroundResource(R.drawable.bg_chip_proses);
        } else {
            holder.status.setBackgroundResource(R.drawable.bg_chip_selesai);
        }

        // Atur Lokasi
        if (monitor.latitude != 0 && monitor.longitude != 0) {
            holder.lokasi.setText("📍Lihat di Maps");
            holder.lokasi.setClickable(true); // Pastikan bisa diklik
            holder.lokasi.setOnClickListener(v -> {
                // Format URI untuk intent geo
                String uriString = "geo:" + monitor.latitude + "," + monitor.longitude + "?q=" + monitor.latitude + "," + monitor.longitude + "(" + monitor.name + ")";
                Uri gmmIntentUri = Uri.parse(uriString);

                // Buat Intent untuk menampilkan peta
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);

                // Cek apakah ada aplikasi yang bisa menangani intent ini
                if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(mapIntent);
                } else {
                    Toast.makeText(context, "Tidak ada aplikasi peta yang ditemukan", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            holder.lokasi.setText("-");
            holder.lokasi.setClickable(false); // Pastikan tidak bisa diklik jika tidak ada data
        }
    }

    @Override public int getItemCount() { return monitorList.size(); }

    public static class MonitorViewHolder extends RecyclerView.ViewHolder {
        TextView nama, noRumah, pesan, prioritas, status, waktu, lokasi;
        public MonitorViewHolder(@NonNull View itemView) {
            super(itemView);
            nama = itemView.findViewById(R.id.tv_monitor_nama);
            noRumah = itemView.findViewById(R.id.tv_monitor_no_rumah);
            pesan = itemView.findViewById(R.id.tv_monitor_pesan);
            prioritas = itemView.findViewById(R.id.tv_monitor_prioritas);
            status = itemView.findViewById(R.id.tv_monitor_status);
            waktu = itemView.findViewById(R.id.tv_monitor_waktu);
            lokasi = itemView.findViewById(R.id.tv_monitor_lokasi);
        }
    }
}