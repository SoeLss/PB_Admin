package com.example.pbv2;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GrafikFragment extends Fragment {

    private PieChart pieChart;
    private BarChart barChart;
    private Spinner spinnerPerumahan;
    private DatabaseReference databaseReference;

    private List<Monitor> allMonitorList = new ArrayList<>();
    private List<String> perumahanNameList = new ArrayList<>();
    private Map<String, String> perumahanKeyNameMap = new HashMap<>(); // Menyimpan nama -> key

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grafik, container, false);

        pieChart = view.findViewById(R.id.pie_chart_prioritas);
        barChart = view.findViewById(R.id.bar_chart_status);
        spinnerPerumahan = view.findViewById(R.id.spinner_perumahan_grafik);
        databaseReference = FirebaseDatabase.getInstance().getReference("perumahan");

        fetchData();

        return view;
    }

    private void fetchData() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                allMonitorList.clear();
                perumahanNameList.clear();
                perumahanKeyNameMap.clear();
                perumahanNameList.add("Semua Perumahan");

                for (DataSnapshot perumahanSnapshot : dataSnapshot.getChildren()) {
                    String perumahanNama = perumahanSnapshot.child("info/nama").getValue(String.class);
                    if (perumahanNama != null) {
                        perumahanNameList.add(perumahanNama);
                        perumahanKeyNameMap.put(perumahanNama, perumahanSnapshot.getKey());
                    }
                    // Ambil semua data monitor dari setiap perumahan
                    DataSnapshot monitorSnapshot = perumahanSnapshot.child("monitor");
                    for (DataSnapshot item : monitorSnapshot.getChildren()) {
                        Monitor monitor = item.getValue(Monitor.class);
                        if (monitor != null) {
                            allMonitorList.add(monitor);
                        }
                    }
                }
                setupSpinner();
                updateCharts("Semua Perumahan"); // Tampilkan data gabungan awal
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, perumahanNameList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPerumahan.setAdapter(adapter);

        spinnerPerumahan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPerumahan = parent.getItemAtPosition(position).toString();
                updateCharts(selectedPerumahan);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateCharts(String perumahanNama) {
        List<Monitor> filteredList = new ArrayList<>();
        if (perumahanNama.equals("Semua Perumahan")) {
            filteredList.addAll(allMonitorList);
        } else {
            String selectedKey = perumahanKeyNameMap.get(perumahanNama);
            if (selectedKey != null) {
                // Filter data berdasarkan key perumahan yang dipilih
                DatabaseReference monitorRef = databaseReference.child(selectedKey).child("monitor");
                monitorRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        filteredList.clear();
                        for(DataSnapshot snapshot : dataSnapshot.getChildren()){
                            Monitor monitor = snapshot.getValue(Monitor.class);
                            if(monitor != null){
                                filteredList.add(monitor);
                            }
                        }
                        processDataForCharts(filteredList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
                return; // Return agar tidak menjalankan processDataForCharts di bawah
            }
        }
        processDataForCharts(filteredList);
    }

    private void processDataForCharts(List<Monitor> data) {
        // Proses data untuk Pie Chart (Prioritas)
        Map<String, Integer> priorityCount = new HashMap<>();
        for (Monitor monitor : data) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                priorityCount.put(monitor.priority, priorityCount.getOrDefault(monitor.priority, 0) + 1);
            }
        }
        setupPieChart(priorityCount);

        // Proses data untuk Bar Chart (Status)
        Map<String, Integer> statusCount = new HashMap<>();
        for (Monitor monitor : data) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                statusCount.put(monitor.status, statusCount.getOrDefault(monitor.status, 0) + 1);
            }
        }
        setupBarChart(statusCount);
    }

    private void setupPieChart(Map<String, Integer> data) {
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Prioritas");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Prioritas");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void setupBarChart(Map<String, Integer> data) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Status");
        dataSet.setColors(ColorTemplate.PASTEL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);

        // Atur label untuk X-Axis
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);

        barChart.animateY(1000);
        barChart.invalidate();
    }
}