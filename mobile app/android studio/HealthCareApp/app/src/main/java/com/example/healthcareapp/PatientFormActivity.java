package com.example.healthcareapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.StringRequest;
import org.json.*;
import java.util.*;
import com.android.volley.toolbox.Volley;

public class PatientFormActivity extends AppCompatActivity {
    EditText etNationalId, etFirstName, etSecondName, etEmail, etPassword, etGender, etBirthdate, etWeight, etHeight, etDoctorId;
    EditText etFirstEmergency, etSecondEmergency, etBloodType, etBloodPressure, etPregnant, etLiver, etDiabetes;
    Button btnSubmit;
    String nationalId = null;


    static final String PATIENT_ADD_URL = ApiConfig.getApiUrl("connection/patient_add.php");

    static final String PATIENT_UPDATE_URL = ApiConfig.getApiUrl("connection/patient_update.php");



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_form);

        etNationalId = findViewById(R.id.etNationalId);
        etFirstName = findViewById(R.id.etFirstName);
        etSecondName = findViewById(R.id.etSecondName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etGender = findViewById(R.id.etGender);
        etBirthdate = findViewById(R.id.etBirthdate);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        etDoctorId = findViewById(R.id.etDoctorId);
        etFirstEmergency = findViewById(R.id.etFirstEmergency);
        etSecondEmergency = findViewById(R.id.etSecondEmergency);
        etBloodType = findViewById(R.id.etBloodType);
        etBloodPressure = findViewById(R.id.etBloodPressure);
        etPregnant = findViewById(R.id.etPregnant);
        etLiver = findViewById(R.id.etLiver);
        etDiabetes = findViewById(R.id.etDiabetes);
        btnSubmit = findViewById(R.id.btnSubmitPatient);

        Patient pat = (Patient) getIntent().getSerializableExtra("patient");
        if (pat != null) {
            nationalId = pat.nationalId;
            etNationalId.setEnabled(false);
            etNationalId.setText(pat.nationalId);
            etFirstName.setText(pat.firstName);
            etSecondName.setText(pat.secondName);
            etEmail.setText(pat.email);
            etPassword.setText(pat.password);
            etGender.setText(pat.gender);
            etBirthdate.setText(pat.birthdate);
            etWeight.setText(pat.weight);
            etHeight.setText(pat.height);
            etDoctorId.setText(pat.doctorId);
            etFirstEmergency.setText(pat.firstEmergency);
            etSecondEmergency.setText(pat.secondEmergency);
            etBloodType.setText(pat.bloodType);
            etBloodPressure.setText(pat.bloodPressure);
            etPregnant.setText(pat.pregnant);
            etLiver.setText(pat.liver);
            etDiabetes.setText(pat.diabetes);
            btnSubmit.setText("Mettre à jour");
        }

        btnSubmit.setOnClickListener(v -> submitPatient());
    }

    private void submitPatient() {
        String nationalIdVal = etNationalId.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String secondName = etSecondName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String birthdate = etBirthdate.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();
        String height = etHeight.getText().toString().trim();
        String doctorId = etDoctorId.getText().toString().trim();
        String firstEmergency = etFirstEmergency.getText().toString().trim();
        String secondEmergency = etSecondEmergency.getText().toString().trim();
        String bloodType = etBloodType.getText().toString().trim();
        String bloodPressure = etBloodPressure.getText().toString().trim();
        String pregnant = etPregnant.getText().toString().trim();
        String liver = etLiver.getText().toString().trim();
        String diabetes = etDiabetes.getText().toString().trim();

        if (nationalIdVal.isEmpty() || firstName.isEmpty() || secondName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Champs obligatoires!", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = (nationalId == null) ? PATIENT_ADD_URL : PATIENT_UPDATE_URL;
        Map<String, String> params = new HashMap<>();
        params.put("national_id", nationalIdVal);
        params.put("first_name", firstName);
        params.put("second_name", secondName);
        params.put("email", email);
        params.put("password", password);
        params.put("gender", gender);
        params.put("birthdate", birthdate);
        params.put("weight", weight);
        params.put("height", height);
        params.put("doctor_id", doctorId);
        params.put("first_emergency_number", firstEmergency);
        params.put("second_emergency_number", secondEmergency);
        params.put("blood_type", bloodType);
        params.put("blood_pressure", bloodPressure);
        params.put("pregnant", pregnant);
        params.put("liver", liver);
        params.put("diabetes", diabetes);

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