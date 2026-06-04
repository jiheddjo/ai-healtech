package com.example.healthcareapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.util.*;

public class DoctorFormActivity extends AppCompatActivity {
    EditText etFirstName, etSecondName, etEmail, etPassword, etMedicalId, etHospitalId;
    Button btnSubmit;
    String doctorId = null;

    static final String DOCTOR_ADD_URL = ApiConfig.getApiUrl("connection/doctor_add.php");

    static final String DOCTOR_UPDATE_URL = ApiConfig.getApiUrl("connection/doctor_update.php");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_form);

        etFirstName = findViewById(R.id.etFirstName);
        etSecondName = findViewById(R.id.etSecondName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etMedicalId = findViewById(R.id.etMedicalId);
        etHospitalId = findViewById(R.id.etHospitalId);
        btnSubmit = findViewById(R.id.btnSubmitDoctor);

        Doctor doc = (Doctor) getIntent().getSerializableExtra("doctor");
        if (doc != null) {
            doctorId = doc.doctorId;
            etFirstName.setText(doc.fristName);
            etSecondName.setText(doc.secondName);
            etEmail.setText(doc.email);
            etPassword.setText(doc.password);
            etMedicalId.setText(doc.medicalId);
            etHospitalId.setText(doc.hospitalClinicId);
            btnSubmit.setText("Mettre à jour");
        }

        btnSubmit.setOnClickListener(v -> submitDoctor());
    }

    private void submitDoctor() {
        String firstName = etFirstName.getText().toString().trim();
        String secondName = etSecondName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String medicalId = etMedicalId.getText().toString().trim();
        String hospitalId = etHospitalId.getText().toString().trim();

        if (firstName.isEmpty() || secondName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Champs obligatoires!", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = (doctorId == null) ? DOCTOR_ADD_URL : DOCTOR_UPDATE_URL;
        Map<String, String> params = new HashMap<>();
        if (doctorId != null) params.put("doctor_id", doctorId);
        params.put("frist_name", firstName);
        params.put("second_name", secondName);
        params.put("email", email);
        params.put("password", password);
        params.put("medical_id", medicalId);
        params.put("hospital_clinic_id", hospitalId);

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success")) {
                            Toast.makeText(this, "Succès", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, json.optString("message","Erreur"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) { Toast.makeText(this, "Erreur: "+e.getMessage(), Toast.LENGTH_SHORT).show(); }
                },
                error -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
        ) {
            @Override protected Map<String, String> getParams() { return params; }
        };
        Volley.newRequestQueue(this).add(req);
    }
}