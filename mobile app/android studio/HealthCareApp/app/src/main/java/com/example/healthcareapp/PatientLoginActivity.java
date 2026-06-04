package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class PatientLoginActivity extends AppCompatActivity {

    ImageButton btnBack;

    private static final String LOGIN_URL =
            ApiConfig.getApiUrl("connection/login.php");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_login);

        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvGoSignup = findViewById(R.id.tv_go_signup);

        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(this, PatientSignupActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Entrez email et mot de passe", Toast.LENGTH_SHORT).show();
                return;
            }

            doLogin(email, password);
        });
    }

    private void doLogin(String email, String password) {
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                LOGIN_URL,
                response -> {
                    Log.e("LOGIN_RAW", response);
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);

                        if (!success) {
                            String message = json.optString("message", "Login échoué");
                            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String role = json.optString("role", "").trim();


                        String id = json.optString("id", "").trim();
                        if (id.isEmpty()) id = json.optString("ID", "").trim();

                        String token = json.optString("token", "").trim();
                        if (token.isEmpty()) token = "ok";

                        String firstName = json.optString("first_name", "").trim();
                        String secondName = json.optString("second_name", "").trim();
                        if (firstName.isEmpty()) firstName = json.optString("frist_name", "").trim();

                        String fullName = (firstName + " " + secondName).trim();


                        String doctorId = json.optString("doctor_id", "").trim();


                        String nationalId = id;

                        getSharedPreferences("session", MODE_PRIVATE)
                                .edit()
                                .putString("token", token)
                                .putString("role", role)


                                .putString("id", id)


                                .putString("national_id", nationalId)

                                .putString("first_name", firstName)
                                .putString("second_name", secondName)
                                .putString("doctor_id", doctorId)
                                .apply();

                        getSharedPreferences("healthcare_prefs", MODE_PRIVATE)
                                .edit()
                                .putString("patient_name", fullName.isEmpty() ? "Nom Prénom" : fullName)
                                .apply();

                        if ("patient".equalsIgnoreCase(role)) {
                            startActivity(new Intent(this, PatientHomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Role non patient: " + role, Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Réponse invalide (JSON): " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur réseau: " + error.toString(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        queue.add(request);
    }
}