package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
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

public class DoctorProfileActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_doctor_profile.php");


    private TextView tvDoctorName, tvDoctorId, tvEmail;
    private Button btnEdit, btnChangePassword, btnLogout , btnWorkHours;

    private ImageButton btnBack;

    private int doctorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile);

        tvDoctorName = findViewById(R.id.tvDoctorName);
        tvDoctorId = findViewById(R.id.tvDoctorId);

        tvEmail = findViewById(R.id.tvEmail);


        btnEdit = findViewById(R.id.btnEdit);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);
        btnWorkHours = findViewById(R.id.btnWorkHours);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        btnWorkHours.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorProfileActivity.this, DoctorAvailabilityActivity.class);
            startActivity(intent);
        });



        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }

        // placeholders
        tvDoctorName.setText("—");
        tvDoctorId.setText("ID: " + doctorId);
        tvEmail.setText("Email: —");

        btnEdit.setOnClickListener(v ->
                Toast.makeText(this, "Modifier profil (prochaine étape)", Toast.LENGTH_SHORT).show()
        );

        btnChangePassword.setOnClickListener(v ->
                Toast.makeText(this, "Changer mot de passe (prochaine étape)", Toast.LENGTH_SHORT).show()
        );

        btnLogout.setOnClickListener(v -> doLogout());

        loadDoctorProfile();
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorProfileActivity.this, EditDoctorProfileActivity.class);
            startActivity(intent);
        });

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorProfileActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });
    }


    private void loadDoctorProfile() {
        String url = API_URL + "?doctor_id=" + doctorId;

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

                        JSONObject d = json.optJSONObject("doctor");
                        if (d == null) {
                            toast("Doctor vide");
                            return;
                        }

                        String fullName = d.optString("full_name", "—");
                        String specialty = d.optString("specialty", "—");
                        String email = d.optString("email", "—");
                        String phone = d.optString("phone", "—");

                        String medicalId = d.optString("medical_id", "");
                        String clinicId = d.optString("hospital_clinic_id", "");

                        tvDoctorName.setText(fullName);


                        String idLine = "ID: " + doctorId;
                        if (!medicalId.isEmpty()) idLine += " | Medical: " + medicalId;
                        if (!clinicId.isEmpty()) idLine += " | Clinic: " + clinicId;
                        tvDoctorId.setText(idLine);


                        tvEmail.setText("Email: " + email);


                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );

        queue.add(req);
    }

    private void doLogout() {
        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        dsp.edit().clear().apply();

        Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}