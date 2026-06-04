package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChangePasswordActivity extends AppCompatActivity {

    EditText etOldPassword, etNewPassword, etConfirmPassword, etOtp;
    Button btnChangePassword, btnRequestOtp;
    ImageButton btnBack;

    static final String OTP_URL = "http://192.168.1.20/healtech_api/connection/request_password_otp.php";
    static final String VERIFY_URL = "http://192.168.1.20/healtech_api/connection/verify_otp_and_change_password.php";

    private boolean otpRequestInProgress = false;

    // Session
    private String role;
    private String nationalId;
    private String doctorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        etOldPassword = findViewById(R.id.et_old_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        etOtp = findViewById(R.id.et_otp);
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnRequestOtp = findViewById(R.id.btn_request_otp);
        btnBack = findViewById(R.id.btn_back);

        SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);
        role = session.getString("role", ""); // IMPORTANT: sauvegarder role au login
        nationalId = session.getString("national_id", "");
        doctorId = session.getString("doctor_id", "");



        btnBack.setOnClickListener(v -> finish());

        btnRequestOtp.setOnClickListener(v -> requestOtp());

        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private boolean isSessionValid() {
        if (role == null || role.isEmpty()) return false;
        if (role.equals("patient")) return nationalId != null && !nationalId.isEmpty();
        if (role.equals("doctor")) return doctorId != null && !doctorId.isEmpty();
        return false;
    }

    private Map<String, String> buildIdentityParams() {
        Map<String, String> params = new HashMap<>();
        params.put("role", role);
        if ("patient".equals(role)) params.put("national_id", nationalId);
        if ("doctor".equals(role)) params.put("doctor_id", doctorId);
        return params;
    }

    private void requestOtp() {
        Log.e("OTP_DEBUG", "Click OTP at " + System.currentTimeMillis());

        if (otpRequestInProgress) {
            Log.e("OTP_DEBUG", "Rejected click: request already in progress");
            return;
        }

        if (!isSessionValid()) {
            Toast.makeText(this, "Session invalide (role/id manquant).", Toast.LENGTH_LONG).show();
            return;
        }

        otpRequestInProgress = true;
        btnRequestOtp.setEnabled(false);

        String uniqueId = UUID.randomUUID().toString();
        Log.e("OTP_DEBUG", "unique_id = " + uniqueId);

        StringRequest req = new StringRequest(Request.Method.POST, OTP_URL,
                response -> {
                    btnRequestOtp.setEnabled(true);
                    otpRequestInProgress = false;

                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success")) {
                            Toast.makeText(this, "Un code a été envoyé par email.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Erreur: " + json.optString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Réponse serveur invalide (non JSON).", Toast.LENGTH_LONG).show();
                        Log.e("OTP_DEBUG", "Bad response: " + response);
                    }
                },
                error -> {
                    btnRequestOtp.setEnabled(true);
                    otpRequestInProgress = false;

                    String msg = "Erreur réseau.";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        msg = "Erreur serveur: " + new String(error.networkResponse.data);
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    Log.e("OTP_DEBUG", "OTP error", error);
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = buildIdentityParams();
                params.put("unique_id", uniqueId);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }

    private void changePassword() {
        if (!isSessionValid()) {
            Toast.makeText(this, "Session invalide (role/id manquant).", Toast.LENGTH_LONG).show();
            return;
        }

        String oldPass = etOldPassword.getText().toString().trim();
        String newPass = etNewPassword.getText().toString().trim();
        String confirmPass = etConfirmPassword.getText().toString().trim();
        String otp = etOtp.getText().toString().trim();

        if (newPass.isEmpty() || confirmPass.isEmpty() || otp.isEmpty()) {
            Toast.makeText(this, "Nouveau mot de passe, confirmation et OTP sont obligatoires.", Toast.LENGTH_LONG).show();
            return;
        }

        if (newPass.length() < 6) {
            Toast.makeText(this, "Mot de passe trop court (min 6).", Toast.LENGTH_LONG).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas.", Toast.LENGTH_LONG).show();
            return;
        }

        StringRequest req = new StringRequest(Request.Method.POST, VERIFY_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success")) {
                            Toast.makeText(this, "Mot de passe changé avec succès!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Erreur: " + json.optString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Réponse invalide: " + response, Toast.LENGTH_LONG).show();
                        Log.e("CHANGE_PASS", "Bad JSON", e);
                    }
                },
                error -> {
                    String msg = "Erreur réseau.";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        msg = "Erreur serveur: " + new String(error.networkResponse.data);
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = buildIdentityParams();
                params.put("otp", otp);
                params.put("new_password", newPass);


                if (!oldPass.isEmpty()) {
                    params.put("current_password", oldPass);
                }

                return params;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }
}