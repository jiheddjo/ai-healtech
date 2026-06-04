package com.example.healthcareapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONObject;
import java.util.*;

public class PatientSignupActivity extends AppCompatActivity {

    EditText etNationalId, etFirstName, etSecondName, etEmail, etPassword, etConfirm,
            etFirstEmergency, etSecondEmergency, etBirthdate, etWeight, etHeight, etDoctorId;
    Spinner spBloodType;
    Switch swBloodPressure, swPregnant, swLiver, swDiabetes;
    RadioGroup rgGender;
    Button btnSignup;
    ImageButton btnBack;
    String[] bloodTypes = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_signup);

        etNationalId = findViewById(R.id.et_national_id);
        etFirstName = findViewById(R.id.et_first_name);
        etSecondName = findViewById(R.id.et_second_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);
        etFirstEmergency = findViewById(R.id.et_first_emergency_number);
        etSecondEmergency = findViewById(R.id.et_second_emergency_number);
        etBirthdate = findViewById(R.id.et_birthdate);
        etWeight = findViewById(R.id.et_weight);
        etHeight = findViewById(R.id.et_height);
        etDoctorId = findViewById(R.id.et_doctor_id);

        rgGender = findViewById(R.id.rg_gender);
        spBloodType = findViewById(R.id.sp_blood_type);

        swBloodPressure = findViewById(R.id.sw_blood_pressure);
        swPregnant = findViewById(R.id.sw_pregnant);
        swLiver = findViewById(R.id.sw_liver);
        swDiabetes = findViewById(R.id.sw_diabetes);

        btnSignup = findViewById(R.id.btn_signup);
        btnBack = findViewById(R.id.btn_back);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBloodType.setAdapter(adapter);

        etBirthdate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, day) -> {
                etBirthdate.setText(year + "-" + String.format("%02d", month+1) + "-" + String.format("%02d", day));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        btnBack.setOnClickListener(v -> finish());

        btnSignup.setOnClickListener(v -> signup());
    }

    private void signup() {
        String nationalId = etNationalId.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String secondName = etSecondName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();
        String firstEmergency = etFirstEmergency.getText().toString().trim();
        String secondEmergency = etSecondEmergency.getText().toString().trim();
        String gender;
        int genderId = rgGender.getCheckedRadioButtonId();
        if (genderId == -1) {
            Toast.makeText(this, "Sélectionne le genre", Toast.LENGTH_SHORT).show();
            return;
        } else {
            String genre = ((RadioButton)findViewById(genderId)).getText().toString();
            gender = genre.equalsIgnoreCase("Homme") ? "male" : "female";
        }
        String birthdate = etBirthdate.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();
        String height = etHeight.getText().toString().trim();
        String bloodType = spBloodType.getSelectedItem().toString();

        String bloodPressure = swBloodPressure.isChecked() ? "Y" : "N";
        String pregnant = swPregnant.isChecked() ? "Y" : "N";
        String liver = swLiver.isChecked() ? "Y" : "N";
        String diabetes = swDiabetes.isChecked() ? "Y" : "N";
        String doctorId = etDoctorId.getText().toString().trim();

        if (TextUtils.isEmpty(nationalId) || TextUtils.isEmpty(firstName) || TextUtils.isEmpty(secondName) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm)
                || TextUtils.isEmpty(firstEmergency) || TextUtils.isEmpty(birthdate)
                || TextUtils.isEmpty(weight) || TextUtils.isEmpty(height) || TextUtils.isEmpty(doctorId)) {
            Toast.makeText(this, "Remplis tous les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, "Mots de passe différents", Toast.LENGTH_SHORT).show();
            return;
        }

        String URL = ApiConfig.getApiUrl("connection/P_register.php");

        Map<String, String> params = new HashMap<>();
        params.put("national_id", nationalId);
        params.put("first_name", firstName);
        params.put("second_name", secondName);
        params.put("email", email);
        params.put("password", password);
        params.put("first_emergency_number", firstEmergency);
        params.put("second_emergency_number", secondEmergency);
        params.put("gender", gender);
        params.put("birthdate", birthdate);
        params.put("weight", weight);
        params.put("height", height);
        params.put("blood_type", bloodType);
        params.put("blood_pressure", bloodPressure);
        params.put("pregnant", pregnant);
        params.put("liver", liver);
        params.put("diabetes", diabetes);
        params.put("doctor_id", doctorId);

        btnSignup.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, URL,
                response -> {
                    btnSignup.setEnabled(true);
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success")) {
                            // Récupère doctor_id depuis la réponse si l'API le renvoie, sinon prend le champ rempli
                            String firstNameResp = json.optString("first_name", firstName);
                            String secondNameResp = json.optString("second_name", secondName);
                            String doctorIdResp = json.optString("doctor_id", doctorId);

                            // Stocke dans la session
                            getSharedPreferences("session", MODE_PRIVATE)
                                    .edit()
                                    .putString("first_name", firstNameResp)
                                    .putString("second_name", secondNameResp)
                                    .putString("doctor_id", doctorIdResp)
                                    .apply();

                            Toast.makeText(this, "Inscription réussie", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            String msg = json.optString("message", "Erreur inscription (inconnue)");
                            Toast.makeText(this, "Erreur: " + msg, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur serveur (parse): " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnSignup.setEnabled(true);
                    Toast.makeText(this, "Erreur réseau ou serveur", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}