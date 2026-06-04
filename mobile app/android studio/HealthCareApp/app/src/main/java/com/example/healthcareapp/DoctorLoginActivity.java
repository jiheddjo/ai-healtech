package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

public class DoctorLoginActivity extends AppCompatActivity {

    private ImageButton btnBack;


    private static final String LOGIN_URL =
            ApiConfig.getApiUrl("connection/doctor_login.php");


    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoSignup = findViewById(R.id.tv_go_signup);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorSignupActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            String password = etPassword.getText() == null ? "" : etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                toast("Entrez email et mot de passe");
                return;
            }

            btnLogin.setEnabled(false);
            doLogin(email, password);
        });
    }

    private void doLogin(String email, String password) {
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                LOGIN_URL,
                response -> {
                    btnLogin.setEnabled(true);

                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);

                        if (!success) {
                            toast(json.optString("message", "Login échoué"));
                            return;
                        }

                        JSONObject doctor = json.optJSONObject("doctor");
                        if (doctor == null) {
                            toast("Réponse docteur invalide (doctor null)");
                            return;
                        }

                        int doctorId = doctor.optInt("doctor_id", 0);
                        String firstName = doctor.optString("first_name", "").trim();
                        String secondName = doctor.optString("second_name", "").trim();
                        String emailResp = doctor.optString("email", "").trim();

                        if (doctorId <= 0) {
                            toast("doctor_id manquant/invalid");
                            return;
                        }


                        SharedPreferences sp = getSharedPreferences("doctor_session", MODE_PRIVATE);
                        sp.edit()
                                .putInt("doctor_id", doctorId)
                                .putString("first_name", firstName)
                                .putString("second_name", secondName)
                                .putString("email", emailResp)
                                .apply();


                        SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);
                        session.edit()
                                .putString("national_id", String.valueOf(doctorId))
                                .apply();


                        int savedId = sp.getInt("doctor_id", 0);
                        if (savedId <= 0) {
                            toast("Erreur: session non sauvegardée");
                            return;
                        }

                        toast("Bienvenue Dr. " + (firstName.isEmpty() ? "" : firstName));

                        startActivity(new Intent(this, DoctorHomeActivity.class));
                        finish();

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> {
                    btnLogin.setEnabled(true);

                    String body = "";
                    int code = -1;
                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode;
                        if (error.networkResponse.data != null) body = new String(error.networkResponse.data);
                    }
                    toast("Erreur réseau HTTP=" + code + " " + body);
                }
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

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}