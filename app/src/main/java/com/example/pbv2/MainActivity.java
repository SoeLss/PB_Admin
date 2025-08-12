package com.example.pbv2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    EditText loginUsername, loginPassword;
    Button loginButton;

    // Definisikan nama untuk SharedPreferences dan key-nya
    public static final String PREFS_NAME = "LoginPrefs";
    public static final String IS_LOGGED_IN = "isLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ================== LANGKAH 1: CEK STATUS LOGIN ==================
        // Dapatkan SharedPreferences
        SharedPreferences settings = getSharedPreferences(PREFS_NAME, 0);
        boolean isLoggedIn = settings.getBoolean(IS_LOGGED_IN, false); // Defaultnya false

        // Jika sudah login, langsung pindah ke HomeActivity
        if (isLoggedIn) {
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // Tutup MainActivity agar tidak bisa kembali ke sini
            return; // Hentikan eksekusi sisa kode di onCreate
        }
        // ===============================================================

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loginUsername = findViewById(R.id.login_email);
        loginPassword = findViewById(R.id.login_password);
        loginButton = findViewById(R.id.login_button);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = loginUsername.getText().toString().trim();
                String password = loginPassword.getText().toString().trim();

                if (username.equals("admin") && password.equals("admin123")) {
                    // ============= LANGKAH 2: SIMPAN STATUS LOGIN ==============
                    // Dapatkan SharedPreferences dan Editor-nya
                    SharedPreferences settings = getSharedPreferences(PREFS_NAME, 0);
                    SharedPreferences.Editor editor = settings.edit();

                    // Simpan status login menjadi true
                    editor.putBoolean(IS_LOGGED_IN, true);

                    // Terapkan perubahan
                    editor.apply();
                    // =========================================================

                    Toast.makeText(MainActivity.this, "Login Berhasil!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Username atau Password Salah", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}