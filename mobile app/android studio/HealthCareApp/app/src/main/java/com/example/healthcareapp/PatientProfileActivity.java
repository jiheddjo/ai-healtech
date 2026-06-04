package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONObject;

public class PatientProfileActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    private TextView tvPatientName;
    private TextView tvPatientId;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvAddress;

    private Button btnEditProfile;
    private Button btnChangePassword;
    private Button btnLogout;

    // Old prefs (demo)
    private static final String PREFS = "healthcare_prefs";
    private static final String KEY_NAME = "patient_name";
    private static final String KEY_EMAIL = "patient_email";


    private static final String SESSION_PREFS = "session";


    private static final String PROFILE_URL =
            ApiConfig.getApiUrl("connection/get_patient_profile.php");




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile);

        tvPatientName = findViewById(R.id.tvPatientName);
        tvPatientId = findViewById(R.id.tvPatientId);
        tvEmail = findViewById(R.id.tvEmail);


        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);


        fillProfile();


        loadProfileFromApi();

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientEditProfileActivity.class);
            startActivity(intent);
        });

        btnChangePassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ChangePasswordActivity.class));
        });
        btnLogout.setOnClickListener(v -> confirmLogout());

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_profile);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, PatientHomeActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_appointments) {
                startActivity(new Intent(this, PatientAppointmentsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            } else if (id == R.id.nav_nearest_hospital) {

                android.net.Uri gmmIntentUri = android.net.Uri.parse("geo:0,0?q=nearest hospital");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, "Google Maps non installé", Toast.LENGTH_LONG).show();
                }
                return true;
            }
            else if (id == R.id.nav_chatbot) {
                startActivity(new Intent(this, MainActivity.class)); // remplace MainActivity par ton activity "Chatbot" si nom différent
                return true;
            }
            return false;
        });
    }

    private void fillProfile() {

        SharedPreferences session = getSharedPreferences(SESSION_PREFS, MODE_PRIVATE);
        String first = session.getString("first_name", "").trim();
        String second = session.getString("second_name", "").trim();
        String emailSession = session.getString("email", "").trim();
        String nationalId = session.getString("national_id", "").trim(); // will be filled after API

        String fullName = (first + " " + second).trim();


        if (fullName.isEmpty() && emailSession.isEmpty()) {
            SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
            fullName = sp.getString(KEY_NAME, "Nom Prénom");
            emailSession = sp.getString(KEY_EMAIL, "patient@email.com");
        }

        if (fullName == null || fullName.trim().isEmpty()) fullName = "Patient";

        tvPatientName.setText(fullName);
        tvPatientId.setText("ID: " + (nationalId.isEmpty() ? "—" : nationalId));

        if (emailSession.isEmpty()) {
            tvEmail.setText("Email: —");
        } else {
            tvEmail.setText("Email: " + emailSession);
        }


    }

    private void loadProfileFromApi() {
        SharedPreferences session = getSharedPreferences(SESSION_PREFS, MODE_PRIVATE);

        String first = session.getString("first_name", "").trim();
        String second = session.getString("second_name", "").trim();

        if (first.isEmpty() || second.isEmpty()) {

            return;
        }

        String url = PROFILE_URL
                + "?first_name=" + android.net.Uri.encode(first)
                + "&second_name=" + android.net.Uri.encode(second);

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);

                        if (!success) {
                            toast(json.optString("message", "Erreur profil"));
                            return;
                        }

                        JSONObject profile = json.optJSONObject("profile");
                        if (profile == null) {
                            toast("Profil vide");
                            return;
                        }

                        String nationalId = profile.optString("national_id", "").trim();
                        String firstName = profile.optString("first_name", "").trim();
                        String secondName = profile.optString("second_name", "").trim();
                        String email = profile.optString("email", "").trim();

                        String fullName = (firstName + " " + secondName).trim();
                        if (!fullName.isEmpty()) tvPatientName.setText(fullName);

                        tvPatientId.setText("ID: " + (nationalId.isEmpty() ? "—" : nationalId));
                        tvEmail.setText("Email: " + (email.isEmpty() ? "—" : email));

                        // Cache in session
                        session.edit()
                                .putString("national_id", nationalId)
                                .putString("email", email)
                                .apply();

                    } catch (Exception e) {
                        toast("Réponse profil invalide: " + e.getMessage());
                    }
                },
                error -> {
                    String body = "";
                    int code = -1;
                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode;
                        if (error.networkResponse.data != null) body = new String(error.networkResponse.data);
                    }
                    toast("Erreur profil HTTP=" + code + " " + body);
                }
        );

        queue.add(req);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui", (d, which) -> doLogout())
                .setNegativeButton("Non", null)
                .show();
    }

    private void doLogout() {

        getSharedPreferences(SESSION_PREFS, MODE_PRIVATE).edit().clear().apply();
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().clear().apply();

        Intent i = new Intent(this, WelcomeActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}