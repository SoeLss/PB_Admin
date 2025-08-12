package com.example.pbv2;

import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserFragment extends Fragment {

    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private List<User> allUsersList; // Daftar utama semua pengguna
    private DatabaseReference databaseReference;
    private Spinner spinnerPerumahan, spinnerRole;
    private EditText etSearch;

    private List<String> perumahanNameList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_user);
        spinnerPerumahan = view.findViewById(R.id.spinner_perumahan);
        spinnerRole = view.findViewById(R.id.spinner_role);
        etSearch = view.findViewById(R.id.et_user_search);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        allUsersList = new ArrayList<>();
        perumahanNameList = new ArrayList<>();
        adapter = new UserAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("perumahan");
        fetchDataAndSetupFilters();

        return view;
    }

    private void fetchDataAndSetupFilters() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                allUsersList.clear();
                perumahanNameList.clear();
                perumahanNameList.add("Semua Perumahan"); // Opsi default

                for (DataSnapshot perumahanSnapshot : dataSnapshot.getChildren()) {
                    String perumahanNama = perumahanSnapshot.child("info/nama").getValue(String.class);
                    if (perumahanNama != null) {
                        perumahanNameList.add(perumahanNama);

                        DataSnapshot usersSnapshot = perumahanSnapshot.child("users");
                        for(DataSnapshot userSnapshot : usersSnapshot.getChildren()){
                            User user = userSnapshot.getValue(User.class);
                            if(user != null){
                                user.perumahanName = perumahanNama; // Tambahkan nama perumahan ke objek user
                                allUsersList.add(user);
                            }
                        }
                    }
                }
                setupSpinners();
                applyFilters(); // Tampilkan semua data pada awalnya
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });

        // Listener untuk search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSpinners() {
        // Setup Spinner Perumahan
        ArrayAdapter<String> perumahanAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, perumahanNameList);
        perumahanAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPerumahan.setAdapter(perumahanAdapter);
        spinnerPerumahan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { applyFilters(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Setup Spinner Role
        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.roles_array, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { applyFilters(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void applyFilters() {
        List<User> filteredList = new ArrayList<>(allUsersList);

        // Filter berdasarkan Perumahan
        String selectedPerumahan = spinnerPerumahan.getSelectedItem().toString();
        if (!selectedPerumahan.equals("Semua Perumahan")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                filteredList.removeIf(user -> !user.perumahanName.equals(selectedPerumahan));
            }
        }

        // Filter berdasarkan Role
        String selectedRole = spinnerRole.getSelectedItem().toString();
        if (!selectedRole.equals("Semua Role")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                filteredList.removeIf(user -> !user.role.equalsIgnoreCase(selectedRole));
            }
        }

        // Filter berdasarkan Pencarian
        String searchText = etSearch.getText().toString().toLowerCase().trim();
        if(!searchText.isEmpty()){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                filteredList.removeIf(user ->
                        !user.name.toLowerCase().contains(searchText) &&
                                !user.houseNumber.toLowerCase().contains(searchText));
            }
        }

        adapter.filterList(filteredList);
    }
}