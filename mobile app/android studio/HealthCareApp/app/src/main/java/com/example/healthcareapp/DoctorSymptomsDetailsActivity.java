package com.example.healthcareapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorSymptomsDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_symptoms_details);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvSeverity = findViewById(R.id.tvSeverity);
        TextView tvSymptoms = findViewById(R.id.tvSymptoms);

        String patientName = getIntent().getStringExtra("patient_name");
        String date = getIntent().getStringExtra("date");
        String severity = getIntent().getStringExtra("severity");
        String symptoms = getIntent().getStringExtra("symptoms");

        tvTitle.setText(patientName == null ? "Détails" : patientName);
        tvDate.setText(date == null ? "—" : date);
        tvSeverity.setText(severity == null ? "—" : severity);
        tvSymptoms.setText(symptoms == null ? "—" : symptoms);
    }
}