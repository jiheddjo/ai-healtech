package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONObject;
import java.util.*;

public class AdminLoginActivity extends AppCompatActivity {
    EditText etUsername, etPassword;
    Button btnLogin;

    private static final String ADMIN_LOGIN_URL = ApiConfig.getApiUrl("connection/admin_login.php");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin   = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            adminLogin(username, password);
        });
    }

    private void adminLogin(String username, String password) {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, ADMIN_LOGIN_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success", false)) {

                            getSharedPreferences("session", MODE_PRIVATE)
                                    .edit()
                                    .putString("token", json.optString("token", ""))
                                    .putString("role", "admin")
                                    .putString("admin_id", json.optString("admin_id", ""))
                                    .putString("username", json.optString("username", ""))
                                    .apply();
                            startActivity(new Intent(this, AdminDashboardActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, json.optString("message", "Erreur"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username); params.put("password", password);
                return params;
            }
        };
        queue.add(request);
    }
}