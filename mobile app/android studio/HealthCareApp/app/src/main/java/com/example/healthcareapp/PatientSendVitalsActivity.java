package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PatientSendVitalsActivity extends AppCompatActivity {
    ImageButton btnBack;

    private static final String API_URL =
            ApiConfig.getApiUrl("connection/add_patient_vitals.php");




    private static final String[] PREF_CANDIDATES = new String[]{
            "patient_session",
            "user_session",
            "session",
            "patient",
            "patient_users"
    };


    private static final String[] ID_KEYS = new String[]{
            "ID",
            "patient_id",
            "national_id",
            "id",
            "user_id"
    };

    private EditText  etOxygen, etTemperature, etHeartRate;
    private Button btnSendVitals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_send_vitals);


        etOxygen = findViewById(R.id.etOxygen);
        etTemperature = findViewById(R.id.etTemperature);
        etHeartRate = findViewById(R.id.etHeartRate);

        btnSendVitals = findViewById(R.id.btnSendVitals);
        btnBack = findViewById(R.id.btn_back);

        btnSendVitals.setOnClickListener(v -> submit());

        btnBack.setOnClickListener(v -> finish());
    }

    private void submit() {

        final String patientId = findPatientIdFromAnySession();

        if (TextUtils.isEmpty(patientId)) {

            Toast.makeText(
                    this,
                    buildSessionDebugMessage(),
                    Toast.LENGTH_LONG
            ).show();


            startActivity(new Intent(this, PatientLoginActivity.class));
            finish();
            return;
        }



        final String o2 = getText(etOxygen);
        final String temp = normalizeDecimal(getText(etTemperature));
        final String hr = getText(etHeartRate);


        if ( TextUtils.isEmpty(o2) && TextUtils.isEmpty(temp) && TextUtils.isEmpty(hr)) {
            Toast.makeText(this, "Veuillez saisir au moins une mesure.", Toast.LENGTH_SHORT).show();
            return;
        }


        if (!TextUtils.isEmpty(o2) && !isInteger(o2)) {
            etOxygen.setError("SpO2 doit être un nombre (ex: 98)");
            return;
        }
        if (!TextUtils.isEmpty(hr) && !isInteger(hr)) {
            etHeartRate.setError("BPM doit être un nombre (ex: 72)");
            return;
        }
        if (!TextUtils.isEmpty(temp) && !isDecimal(temp)) {
            etTemperature.setError("Température invalide (ex: 36.7)");
            return;
        }


        btnSendVitals.setEnabled(false);

        StringRequest req = new StringRequest(
                Request.Method.POST,
                API_URL,
                response -> {
                    btnSendVitals.setEnabled(true);
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success", false)) {
                            Toast.makeText(this, "Vitaux envoyés.", Toast.LENGTH_SHORT).show();
                            clearFields();
                        } else {
                            Toast.makeText(this, json.optString("message", "Erreur serveur"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Réponse invalide du serveur.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    btnSendVitals.setEnabled(true);
                    Toast.makeText(this, "Erreur réseau.", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();


                p.put("ID", patientId);


                p.put("oxygen", o2);
                p.put("temperture", temp);
                p.put("heart_rate", hr);

                return p;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(req);
    }

    private String findPatientIdFromAnySession() {
        for (String prefName : PREF_CANDIDATES) {
            SharedPreferences sp = getSharedPreferences(prefName, MODE_PRIVATE);

            for (String key : ID_KEYS) {
                String v = sp.getString(key, null);
                if (v != null && !v.trim().isEmpty()) {
                    return v.trim();
                }
            }


            for (String key : ID_KEYS) {
                if (sp.contains(key)) {
                    try {
                        int vi = sp.getInt(key, 0);
                        if (vi > 0) return String.valueOf(vi);
                    } catch (Exception ignored) {}
                }
            }
        }
        return "";
    }

    private String buildSessionDebugMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("Session introuvable.\n");
        sb.append("Prefs testés: ").append(Arrays.toString(PREF_CANDIDATES)).append("\n");
        sb.append("Clés ID testées: ").append(Arrays.toString(ID_KEYS)).append("\n");

        for (String prefName : PREF_CANDIDATES) {
            SharedPreferences sp = getSharedPreferences(prefName, MODE_PRIVATE);
            sb.append(prefName).append("=").append(sp.getAll().toString()).append("\n");
        }
        return sb.toString();
    }

    private void clearFields() {
        etOxygen.setText("");
        etTemperature.setText("");
        etHeartRate.setText("");

    }

    private String getText(EditText et) {
        return (et.getText() == null) ? "" : et.getText().toString().trim();
    }

    private String normalizeDecimal(String s) {
        return s == null ? "" : s.trim().replace(',', '.');
    }

    private boolean isInteger(String s) {
        try {
            Integer.parseInt(s.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isDecimal(String s) {
        try {
            Double.parseDouble(s.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}