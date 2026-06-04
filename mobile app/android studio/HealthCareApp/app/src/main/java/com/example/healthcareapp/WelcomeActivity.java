package com.example.healthcareapp; // garde TON package exact

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class WelcomeActivity extends AppCompatActivity {

    private MaterialCardView cardPatient, cardDoctor , cardAdmin;
    private TextView tvSelectedRole;
    private Button btnLogin, btnSignup;

    private enum Role { NONE, PATIENT, DOCTOR , ADMIN }
    private Role selectedRole = Role.NONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);


        String token = getSharedPreferences("session", MODE_PRIVATE).getString("token", null);
        String role  = getSharedPreferences("session", MODE_PRIVATE).getString("role", "");

        if (token != null) {
            if ("patient".equalsIgnoreCase(role)) {
                startActivity(new Intent(this, PatientHomeActivity.class));
                finish();
                return;
            } else if ("doctor".equalsIgnoreCase(role)) {
                startActivity(new Intent(this, DoctorHomeActivity.class));
                finish();
                return;
            }
        }

        cardPatient = findViewById(R.id.cardPatient);
        cardDoctor = findViewById(R.id.cardDoctor);
        cardAdmin = findViewById(R.id.cardAdmin);
        tvSelectedRole = findViewById(R.id.tvSelectedRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);

        // initial state
        updateUI();

        cardPatient.setOnClickListener(v -> {
            selectedRole = Role.PATIENT;
            updateUI();
        });

        cardDoctor.setOnClickListener(v -> {
            selectedRole = Role.DOCTOR;
            updateUI();
        });

        cardAdmin.setOnClickListener(v -> {
            selectedRole = Role.ADMIN;
            updateUI();
        });

        btnLogin.setOnClickListener(v -> openLogin());
        btnSignup.setOnClickListener(v -> openSignup());
    }

    private void updateUI() {
        boolean enabled = selectedRole != Role.NONE;

        btnLogin.setEnabled(enabled);
        btnSignup.setEnabled(enabled);
        btnLogin.setAlpha(enabled ? 1f : 0.5f);
        btnSignup.setAlpha(enabled ? 1f : 0.5f);

        String roleText = "—";
        if (selectedRole == Role.PATIENT) roleText = "Patient";
        if (selectedRole == Role.DOCTOR) roleText = "Docteur";
        if (selectedRole == Role.ADMIN) roleText = "Admin";
        tvSelectedRole.setText("Sélection : " + roleText);

        setCardSelected(cardPatient, selectedRole == Role.PATIENT);
        setCardSelected(cardDoctor, selectedRole == Role.DOCTOR);
        setCardSelected(cardAdmin, selectedRole == Role.ADMIN);
    }

    private void setCardSelected(MaterialCardView card, boolean selected) {
        card.setStrokeWidth(selected ? dp(2) : dp(1));
        card.setStrokeColor(selected ? getColor(R.color.brand_primary) : 0x12000000);
    }

    private int dp(int v) {
        float d = getResources().getDisplayMetrics().density;
        return (int) (v * d);
    }

    private void openLogin() {
        if (selectedRole == Role.PATIENT) {
            startActivity(new Intent(this, PatientLoginActivity.class));
        } else if (selectedRole == Role.DOCTOR) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
        }
            else if (selectedRole == Role.ADMIN) {
                startActivity(new Intent(this, AdminLoginActivity.class));
            }
    }

    private void openSignup() {
        if (selectedRole == Role.PATIENT) {
            startActivity(new Intent(this, PatientSignupActivity.class));
        } else if (selectedRole == Role.DOCTOR) {
            startActivity(new Intent(this, DoctorSignupActivity.class));
        }
    }
}