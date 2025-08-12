package com.example.pbv2;

import android.os.Bundle;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MonitorDetailActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MonitorAdapter adapter;
    private List<Monitor> monitorList;
    private DatabaseReference databaseReference;
    private TextView tvTitle;
    private MaterialButton btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitor_detail);

        // Ambil data yang dikirim dari intent
        String perumahanKey = getIntent().getStringExtra("PERUMAHAN_KEY");
        String perumahanNama = getIntent().getStringExtra("PERUMAHAN_NAMA");

        // Inisialisasi Views
        tvTitle = findViewById(R.id.tv_detail_title);
        btnKembali = findViewById(R.id.btn_kembali);
        recyclerView = findViewById(R.id.recycler_view_monitor);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        monitorList = new ArrayList<>();
        adapter = new MonitorAdapter(monitorList, this);
        recyclerView.setAdapter(adapter);

        tvTitle.setText("Detail Monitor: " + perumahanNama);
        btnKembali.setOnClickListener(v -> onBackPressed());

        // Ambil data dari Firebase
        if (perumahanKey != null) {
            databaseReference = FirebaseDatabase.getInstance().getReference("perumahan").child(perumahanKey).child("monitor");
            fetchData();
        }
    }

    private void fetchData() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                monitorList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Monitor monitor = snapshot.getValue(Monitor.class);
                    if (monitor != null) {
                        monitorList.add(monitor);
                    }
                }
                // Urutkan data dari yang terbaru (opsional)
                Collections.reverse(monitorList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }
}