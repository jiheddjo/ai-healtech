package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageButton;

public class EditDoctorProfileActivity extends AppCompatActivity {

    private EditText etEmail, etHospital;
    private Button btnSave;
    private ImageButton btnBack;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_doctor_profile);

        etEmail = findViewById(R.id.et_edit_email);
        etHospital = findViewById(R.id.et_edit_hospital);
        btnSave = findViewById(R.id.btn_save_profile);
        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());


        sharedPreferences = getSharedPreferences("DoctorPrefs", MODE_PRIVATE);
        loadCurrentData();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadCurrentData() {

        String currentEmail = sharedPreferences.getString("doctor_email", "");
        String currentHospital = sharedPreferences.getString("doctor_hospital", "");

        etEmail.setText(currentEmail);
        etHospital.setText(currentHospital);
    }

    private void saveProfile() {
        String newEmail = etEmail.getText().toString().trim();
        String newHospital = etHospital.getText().toString().trim();

        if (newEmail.isEmpty()) {
            etEmail.setError("L'email est requis");
            etEmail.requestFocus();
            return;
        }

        if (newHospital.isEmpty()) {
            etHospital.setError("L'hôpital/clinique est requis");
            etHospital.requestFocus();
            return;
        }


        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("doctor_email", newEmail);
        editor.putString("doctor_hospital", newHospital);
        editor.apply();



        Toast.makeText(this, "Profil mis à jour avec succès", Toast.LENGTH_SHORT).show();


        finish();
    }


}