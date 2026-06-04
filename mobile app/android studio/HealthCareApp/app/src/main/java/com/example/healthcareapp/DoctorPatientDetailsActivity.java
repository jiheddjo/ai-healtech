package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;

public class DoctorPatientDetailsActivity extends AppCompatActivity {

    private static final String API_URL = ApiConfig.getApiUrl("connection/get_patient_details.php");

    private TextView tvName, tvId, tvEmail, tvGender, tvBirthdate, tvBloodType, tvBloodPressure, tvWeight, tvHeight;
    private Button btnVitals, btnSymptoms;
    private ImageButton btnBack;
    private String patientIdRaw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patient_details);

        tvName = findViewById(R.id.tvName);
        tvId = findViewById(R.id.tvId);
        tvEmail = findViewById(R.id.tvEmail);
        tvGender = findViewById(R.id.tvGender);
        tvBirthdate = findViewById(R.id.tvBirthdate);
        tvBloodType = findViewById(R.id.tvBloodType);
        tvBloodPressure = findViewById(R.id.tvBloodPressure);
        tvWeight = findViewById(R.id.tvWeight);
        tvHeight = findViewById(R.id.tvHeight);
        btnVitals = findViewById(R.id.btnVitals);
        btnSymptoms = findViewById(R.id.btnSymptoms);
        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        patientIdRaw = getIntent().getStringExtra("patient_id");
        if (patientIdRaw == null || patientIdRaw.trim().isEmpty()) {
            toast("patient_id manquant");
            finish();
            return;
        }
        patientIdRaw = patientIdRaw.trim();


        String cleanPatientId = extractIdValue(patientIdRaw);


        tvName.setText("...");
        tvId.setText("...");
        tvEmail.setText("...");
        tvGender.setText("...");
        tvBirthdate.setText("...");
        tvBloodType.setText("...");
        tvBloodPressure.setText("...");
        tvWeight.setText("...");
        tvHeight.setText("...");

        btnVitals.setOnClickListener(v -> {
            Intent i = new Intent(this, DoctorPatientVitalsActivity.class);
            i.putExtra("patient_id", cleanPatientId);
            startActivity(i);
        });

        btnSymptoms.setOnClickListener(v -> {
            Intent i = new Intent(this, DoctorPatientSymptomsActivity.class);
            i.putExtra("patient_id", cleanPatientId);
            startActivity(i);
        });

        loadPatientDetails(cleanPatientId);
    }


    private String extractIdValue(String raw) {
        if (raw == null) return "";

        String cleaned = raw.replaceFirst("(?i)^id\\s*[:：]\\s*", "");
        return cleaned.trim();
    }

    private void loadPatientDetails(String patientId) {
        String url = API_URL + "?patient_id=" + patientId;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        if (!success) {
                            toast(json.optString("message", "Erreur API"));
                            return;
                        }

                        JSONObject p = json.optJSONObject("patient");
                        if (p == null) {
                            toast("Patient vide");
                            return;
                        }


                        String first = p.optString("first_name", "");
                        String second = p.optString("second_name", "");
                        String name = (first + " " + second).trim();
                        tvName.setText(name.isEmpty() ? "—" : name);


                        tvId.setText(getCleanValue(p.optString("national_id", patientId)));
                        tvEmail.setText(getCleanValue(p.optString("email", "—")));
                        tvGender.setText(getCleanValue(p.optString("gender", "—")));
                        tvBirthdate.setText(getCleanValue(p.optString("birthdate", "—")));
                        tvBloodType.setText(getCleanValue(p.optString("blood_type", "—")));
                        tvBloodPressure.setText(getCleanValue(p.optString("blood_pressure", "—")));
                        tvWeight.setText(getCleanValue(p.optString("weight", "—")));
                        tvHeight.setText(getCleanValue(p.optString("height", "—")));

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );
        queue.add(req);
    }


    private String getCleanValue(String value) {
        if (value == null || value.equals("—")) return value;
        String cleaned = value.replaceFirst("(?i)^id\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^email\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^gender\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^birthdate\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^blood\\s+type\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^blood\\s+pressure\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^weight\\s*[:：]\\s*", "")
                .replaceFirst("(?i)^height\\s*[:：]\\s*", "");
        return cleaned.isEmpty() ? "—" : cleaned;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}