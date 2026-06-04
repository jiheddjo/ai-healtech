package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

public class PatientHomeActivity extends AppCompatActivity {

    private TextView tvPatientName;
    private TextView tvNextDoctor;
    private TextView tvNextDateTime;

    private TextView tvTemp, tvOxygen, tvHeart;

    private Button btnSeeAppointments;
    private Button btnJoinCall;
    private Button btnSendVitals;
    private Button btnSendSymptoms;
    private Button btnLogout;

    private static final String PREFS = "healthcare_prefs";
    private static final String KEY_NAME = "patient_name";

    private static final String LAST_VITALS_URL =
            ApiConfig.getApiUrl("connection/get_patient_last_vitals.php");

    private static final String NEXT_APPT_URL =
            ApiConfig.getApiUrl("connection/get_next_patient_appointment.php");


    private int nextDoctorId = 0;
    private String nextAppointmentId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        String token = getSharedPreferences("session", MODE_PRIVATE).getString("token", null);
        String role = getSharedPreferences("session", MODE_PRIVATE).getString("role", "");
        String roleClean = role == null ? "" : role.trim();
        String tokenClean = token == null ? "" : token.trim();

        if (tokenClean.isEmpty() || !"patient".equalsIgnoreCase(roleClean)) {
            startActivity(new Intent(this, PatientLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_patient_home);

        tvPatientName = findViewById(R.id.tvPatientName);
        tvNextDoctor = findViewById(R.id.tvNextDoctor);
        tvNextDateTime = findViewById(R.id.tvNextDateTime);

        tvTemp = findViewById(R.id.tvTemp);
        tvOxygen = findViewById(R.id.tvOxygen);
        tvHeart = findViewById(R.id.tvHeart);

        btnSeeAppointments = findViewById(R.id.btnSeeAppointments);
        btnJoinCall = findViewById(R.id.btnJoinCall);
        btnSendVitals = findViewById(R.id.btnSendVitals);
        btnSendSymptoms = findViewById(R.id.btnSendSymptoms);
        btnLogout = findViewById(R.id.btnLogout);

        // Nom patient
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        String name = sp.getString(KEY_NAME, "Nom Prénom");
        tvPatientName.setText(name);

        // Defaults
        tvNextDoctor.setText("Chargement...");
        tvNextDateTime.setText("");
        setVitals("--", "--", "--");


        btnJoinCall.setEnabled(false);
        btnJoinCall.setAlpha(0.5f);


        loadLastVitalsFromPatientVitalsTable();


        String firstName = getSharedPreferences("session", MODE_PRIVATE).getString("first_name", "");
        String secondName = getSharedPreferences("session", MODE_PRIVATE).getString("second_name", "");
        if (!firstName.trim().isEmpty() && !secondName.trim().isEmpty()) {
            loadNextAppointment(firstName.trim(), secondName.trim());
        } else {
            tvNextDoctor.setText("Aucun rendez-vous");
            tvNextDateTime.setText("");
        }

        btnSeeAppointments.setOnClickListener(v ->
                startActivity(new Intent(this, PatientAppointmentsActivity.class)));


        btnJoinCall.setOnClickListener(v -> {
            if (nextDoctorId <= 0 || nextAppointmentId.isEmpty() || "0".equals(nextAppointmentId)) {
                toast("RDV manquant pour rejoindre l'appel");
                return;
            }
            Intent i = new Intent(this, PatientJoinMeetActivity.class);
            i.putExtra("doctor_id", nextDoctorId);
            i.putExtra("appointment_id", nextAppointmentId);
            startActivity(i);
        });

        btnSendVitals.setOnClickListener(v ->
                startActivity(new Intent(this, PatientSendVitalsActivity.class)));

        btnSendSymptoms.setOnClickListener(v ->
                startActivity(new Intent(this, PatientSendSymptomsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_appointments) {
                startActivity(new Intent(this, PatientAppointmentsActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, PatientProfileActivity.class));
                return true;
            } else if (id == R.id.nav_nearest_hospital) {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=nearest hospital");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, "Google Maps non installé", Toast.LENGTH_LONG).show();
                }
                return true;
            } else if (id == R.id.nav_chatbot) {
                startActivity(new Intent(this, MainActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLastVitalsFromPatientVitalsTable();
    }

    private void loadLastVitalsFromPatientVitalsTable() {
        SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);

        String id = session.getString("national_id", "");
        if (id == null || id.trim().isEmpty()) id = session.getString("id", ""); // fallback

        final String patientNationalId = id == null ? "" : id.trim();
        if (patientNationalId.isEmpty()) {
            setVitals("--", "--", "--");
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        String url = LAST_VITALS_URL + "?ID=" + Uri.encode(patientNationalId);

        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (!json.optBoolean("success", false)) {
                            setVitals("--", "--", "--");
                            return;
                        }

                        boolean hasData = json.optBoolean("hasData", false);
                        if (!hasData) {
                            setVitals("--", "--", "--");
                            return;
                        }

                        JSONObject data = json.getJSONObject("data");

                        String temp = data.optString("temperture", "--");
                        String oxy = data.optString("oxygen", "--");
                        String heart = data.optString("heart_rate", "--");

                        setVitals(temp, oxy, heart);

                    } catch (Exception e) {
                        toast("Réponse vitaux invalide: " + e.getMessage());
                        setVitals("--", "--", "--");
                    }
                },
                error -> {
                    toast("Erreur réseau vitaux: " + error.toString());
                    setVitals("--", "--", "--");
                }
        );

        queue.add(req);
    }

    private void loadNextAppointment(String firstName, String secondName) {
        RequestQueue queue = Volley.newRequestQueue(this);

        String url = NEXT_APPT_URL
                + "?first_name=" + Uri.encode(firstName)
                + "&second_name=" + Uri.encode(secondName);

        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray arr = json.optJSONArray("result");

                        // reset
                        nextDoctorId = 0;
                        nextAppointmentId = "";

                        if (arr != null && arr.length() > 0) {
                            JSONObject a = arr.getJSONObject(0);

                            String doctorName = a.optString("doctor_name", "").trim();
                            String date = a.optString("date", "").trim();
                            String time = a.optString("time", "").trim();

                            nextDoctorId = a.optInt("doctor_id", 0);
                            nextAppointmentId = a.optString("appointment_id", "").trim();

                            if (doctorName.isEmpty()) doctorName = "Docteur";

                            tvNextDoctor.setText("Dr. " + doctorName);
                            tvNextDateTime.setText(date + " • " + time);

                            boolean canJoin = nextDoctorId > 0
                                    && !nextAppointmentId.isEmpty()
                                    && !"0".equals(nextAppointmentId);

                            btnJoinCall.setEnabled(canJoin);
                            btnJoinCall.setAlpha(canJoin ? 1f : 0.5f);
                        } else {
                            tvNextDoctor.setText("Aucun rendez-vous");
                            tvNextDateTime.setText("");

                            btnJoinCall.setEnabled(false);
                            btnJoinCall.setAlpha(0.5f);
                        }
                    } catch (Exception e) {
                        toast("RDV invalide: " + e.getMessage());
                        btnJoinCall.setEnabled(false);
                        btnJoinCall.setAlpha(0.5f);
                    }
                },
                error -> {
                    toast("Erreur RDV: " + error.toString());
                    btnJoinCall.setEnabled(false);
                    btnJoinCall.setAlpha(0.5f);
                }
        );

        queue.add(req);
    }

    private void setVitals(String temp, String oxy, String heart) {
        tvTemp.setText("Température: " + temp);
        tvOxygen.setText("Oxygène: " + oxy);
        tvHeart.setText("Pouls: " + heart);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}