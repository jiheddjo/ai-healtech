package com.example.healthcareapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONObject;
import java.util.*;

public class DoctorSignupActivity extends AppCompatActivity {

    EditText etFirstName, etSecondName, etEmail, etPassword, etConfirm, etMedicalId, etHospitalClinic;
    Button btnSignup;
    private ImageButton btnBack;
    TextView tvGoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_signup);

        // FindViews
        etFirstName = findViewById(R.id.et_first_name);
        etSecondName = findViewById(R.id.et_second_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);
        etMedicalId = findViewById(R.id.et_medical_id);
        etHospitalClinic = findViewById(R.id.et_hospital_clinic);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        btnSignup = findViewById(R.id.btn_signup);
        tvGoLogin = findViewById(R.id.tv_go_login);

        btnSignup.setOnClickListener(v -> signup());

    }

    private void signup() {
        String fristName = etFirstName.getText().toString().trim();
        String secondName = etSecondName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();
        String medicalId = etMedicalId.getText().toString().trim();
        String hospitalClinicId = etHospitalClinic.getText().toString().trim();

        // Vérification simple
        if(TextUtils.isEmpty(fristName) || TextUtils.isEmpty(secondName) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm) ||
                TextUtils.isEmpty(medicalId) || TextUtils.isEmpty(hospitalClinicId)) {
            Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
        if(!password.equals(confirm)) {
            Toast.makeText(this, "Mots de passe différents", Toast.LENGTH_SHORT).show();
            return;
        }


        String URL = ApiConfig.getApiUrl("connection/D_register.php");


        Map<String,String> params = new HashMap<>();
        params.put("frist_name", fristName);
        params.put("second_name", secondName);
        params.put("email", email);
        params.put("password", password);
        params.put("medical_id", medicalId);
        params.put("hospital_clinic_id", hospitalClinicId);

        btnSignup.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, URL,
                response -> {
                    btnSignup.setEnabled(true);
                    try {
                        JSONObject json = new JSONObject(response);
                        if(json.optBoolean("success")) {
                            Toast.makeText(this, "Inscription médecin réussie", Toast.LENGTH_SHORT).show();
                            finish(); // ou rediriger vers login
                        } else {
                            String msg = json.optString("message", "Erreur inscription");
                            Toast.makeText(this, "Erreur: " + msg, Toast.LENGTH_LONG).show();
                        }
                    } catch(Exception e) {
                        Toast.makeText(this, "Erreur serveur (parse): " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnSignup.setEnabled(true);
                    Toast.makeText(this, "Erreur réseau ou serveur", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String,String> getParams() {
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}