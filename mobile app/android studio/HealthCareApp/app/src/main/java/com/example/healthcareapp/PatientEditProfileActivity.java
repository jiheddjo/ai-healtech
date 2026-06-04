package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONObject;

public class PatientEditProfileActivity extends AppCompatActivity {

    EditText editEmail, editFirstEmergency, editSecondEmergency, editPassword, editPasswordConfirm;
    Button btnSaveProfile;
    ImageButton btnBack;



    private static final String UPDATE_URL =
            ApiConfig.getApiUrl("connection/update_patient_profile.php");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_edit_profile);

        editEmail = findViewById(R.id.editEmail);
        editFirstEmergency = findViewById(R.id.editFirstEmergency);
        editSecondEmergency = findViewById(R.id.editSecondEmergency);
        editPassword = findViewById(R.id.editPassword);
        editPasswordConfirm = findViewById(R.id.editPasswordConfirm);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());


        SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);
        editEmail.setText(session.getString("email", ""));
        editFirstEmergency.setText(session.getString("first_emergency_number", ""));
        editSecondEmergency.setText(session.getString("second_emergency_number", ""));

        btnSaveProfile.setOnClickListener(v -> {
            String email = editEmail.getText().toString().trim();
            String firstEmergency = editFirstEmergency.getText().toString().trim();
            String secondEmergency = editSecondEmergency.getText().toString().trim();
            String password = editPassword.getText().toString();
            String confirm = editPasswordConfirm.getText().toString();

            if (!password.equals(confirm)) {
                Toast.makeText(this, "Les mots de passe ne correspondent pas.", Toast.LENGTH_SHORT).show();
                return;
            }

            String nationalId = session.getString("national_id", "");

            if (nationalId == null || nationalId.isEmpty()) {
                Toast.makeText(this, "ID patient absent de la session !", Toast.LENGTH_LONG).show();
                return;
            }

            StringRequest req = new StringRequest(Request.Method.POST, UPDATE_URL,
                    response -> {
                        try {
                            JSONObject json = new JSONObject(response);
                            if (json.optBoolean("success")) {
                                Toast.makeText(this, "Profil mis à jour.", Toast.LENGTH_SHORT).show();
                                // Mets à jour la session si nécessaire
                                session.edit()
                                        .putString("email", email)
                                        .putString("first_emergency_number", firstEmergency)
                                        .putString("second_emergency_number", secondEmergency)
                                        .apply();
                                finish();
                            } else {
                                Toast.makeText(this, "Erreur: " + json.optString("message"), Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(this, "Erreur d'analyse réponse serveur.", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
            ) {
                @Override
                protected java.util.Map<String, String> getParams() {
                    java.util.Map<String, String> params = new java.util.HashMap<>();
                    params.put("national_id", nationalId);
                    if (!email.isEmpty()) params.put("email", email);
                    if (!firstEmergency.isEmpty()) params.put("first_emergency_number", firstEmergency);
                    if (!secondEmergency.isEmpty()) params.put("second_emergency_number", secondEmergency);
                    if (!password.isEmpty()) params.put("password", password);
                    return params;
                }
            };
            Volley.newRequestQueue(this).add(req);
        });
    }
}