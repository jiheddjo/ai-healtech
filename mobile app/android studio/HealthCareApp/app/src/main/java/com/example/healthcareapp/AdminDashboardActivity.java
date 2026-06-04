package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnManageDoctors, btnManagePatients, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnManageDoctors = findViewById(R.id.btnManageDoctors);
        btnManagePatients = findViewById(R.id.btnManagePatients);
        btnLogout = findViewById(R.id.btnLogout);

        String username = getSharedPreferences("session", MODE_PRIVATE).getString("username", "Admin");
        tvWelcome.setText("Bienvenue, " + username + " !");

        btnManageDoctors.setOnClickListener(v ->
                startActivity(new Intent(this, AdminDoctorsActivity.class)));

        btnManagePatients.setOnClickListener(v ->
                startActivity(new Intent(this, AdminPatientsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
            finish();
        });
    }
}