package com.example.pbv2;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar topAppBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Inisialisasi Views
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        topAppBar = findViewById(R.id.topAppBar);

        // Tampilkan fragment default saat pertama kali dibuka
        if (savedInstanceState == null) {
            replaceFragment(new RekapFragment());
            topAppBar.setTitle("Data Rekap"); // Set judul awal
        }

        // Atur listener untuk item di BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String title = "";

            int itemId = item.getItemId();
            if (itemId == R.id.nav_rekap) {
                selectedFragment = new RekapFragment();
                title = "Data Rekap";
            } else if (itemId == R.id.nav_user) {
                selectedFragment = new UserFragment();
                title = "Data User";
            } else if (itemId == R.id.nav_grafik) {
                selectedFragment = new GrafikFragment();
                title = "Grafik";
            } else if (itemId == R.id.nav_setting) {
                selectedFragment = new SettingFragment();
                title = "Data User";
            }

            if (selectedFragment != null) {
                replaceFragment(selectedFragment);
                topAppBar.setTitle(title); // Update judul di Toolbar
            }

            return true;
        });

    }

    // Method untuk mengganti fragment
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}
