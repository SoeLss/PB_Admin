package com.example.pbv2;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RekapFragment extends Fragment {

    private RecyclerView recyclerView;
    private PerumahanAdapter adapter;
    private List<Perumahan> perumahanList;
    private DatabaseReference databaseReference;
    private TextView tvTotalPerumahan;
    private EditText etSearch;
    private MaterialButton btnTambahPerumahan;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rekap, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_perumahan);
        tvTotalPerumahan = view.findViewById(R.id.tv_total_perumahan);
        etSearch = view.findViewById(R.id.et_search);
        btnTambahPerumahan = view.findViewById(R.id.btn_tambah_perumahan);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        perumahanList = new ArrayList<>();
        adapter = new PerumahanAdapter(perumahanList);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("perumahan");
        fetchDataFromFirebase();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnTambahPerumahan.setOnClickListener(v -> showAddDialog());

        return view;
    }

    private void filter(String text) {
        List<Perumahan> filteredList = new ArrayList<>();
        for (Perumahan item : perumahanList) {
            if (item.getNama().toLowerCase().contains(text.toLowerCase()) ||
                    item.getLokasi().toLowerCase().contains(text.toLowerCase()) ||
                    item.getKontak().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        if (adapter != null) {
            adapter.filterList(filteredList);
        }
    }

    // --- IMPLEMENTASI YANG SEBELUMNYA HILANG ---
    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_perumahan, null); // Pakai ulang layout edit
        builder.setView(dialogView);
        builder.setTitle("Tambah Perumahan Baru");

        final EditText etNama = dialogView.findViewById(R.id.et_edit_nama_popup);
        final EditText etKontak = dialogView.findViewById(R.id.et_edit_kontak_popup);
        final EditText etLokasi = dialogView.findViewById(R.id.et_edit_lokasi_popup);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String nama = etNama.getText().toString().trim();
            String kontak = etKontak.getText().toString().trim();
            String lokasi = etLokasi.getText().toString().trim();

            if (nama.isEmpty() || kontak.isEmpty() || lokasi.isEmpty()) {
                Toast.makeText(getContext(), "Semua field harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            addNewPerumahan(nama, kontak, lokasi);
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void addNewPerumahan(String nama, String kontak, String lokasi) {
        String perumahanKey = databaseReference.push().getKey();
        if (perumahanKey == null) {
            Toast.makeText(getContext(), "Gagal membuat data baru", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> infoData = new HashMap<>();
        infoData.put("nama", nama);
        infoData.put("kontak", kontak);
        infoData.put("lokasi", lokasi);

        Map<String, Object> perumahanData = new HashMap<>();
        perumahanData.put("info", infoData);

        databaseReference.child(perumahanKey).setValue(perumahanData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DatabaseReference daftarRef = FirebaseDatabase.getInstance().getReference("daftar_perumahan");
                daftarRef.child(perumahanKey).setValue(nama);
                Toast.makeText(getContext(), "Perumahan baru berhasil ditambahkan", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Gagal menambahkan data", Toast.LENGTH_SHORT).show();
            }
        });
    }
    // -------------------------------------------

    private void fetchDataFromFirebase() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                perumahanList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    DataSnapshot infoSnapshot = snapshot.child("info");

                    String nama = infoSnapshot.child("nama").getValue(String.class);
                    String kontak = infoSnapshot.child("kontak").getValue(String.class);
                    String lokasi = infoSnapshot.child("lokasi").getValue(String.class);

                    if (nama != null && kontak != null && lokasi != null) {
                        Perumahan perumahan = new Perumahan(nama, kontak, lokasi);
                        perumahan.setKey(snapshot.getKey());
                        perumahanList.add(perumahan);
                    }
                }
                tvTotalPerumahan.setText("Total: " + perumahanList.size());

                if(etSearch.getText().toString().isEmpty()){
                    adapter.filterList(perumahanList);
                } else {
                    filter(etSearch.getText().toString());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}