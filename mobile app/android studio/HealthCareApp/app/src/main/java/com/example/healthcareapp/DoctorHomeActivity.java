package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class DoctorHomeActivity extends AppCompatActivity {


    private static final String COUNT_URL =
            ApiConfig.getApiUrl("connection/get_doctor_today_appointments_count.php");

    private static final String ALERT_COUNT_URL =
            ApiConfig.getApiUrl("connection/get_alerts_count.php");


    private Button btnLogout;

    private TextView tvDoctorName;
    private TextView tvTodayAppointmentsCount;
    private TextView tvCriticalAlerts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);

        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_doctor_home);


        tvDoctorName = findViewById(R.id.tvDoctorName);

        String firstName = dsp.getString("first_name", "").trim();
        String secondName = dsp.getString("second_name", "").trim();
        String fullName = (firstName + " " + secondName).trim();

        if (fullName.isEmpty()) fullName = "—";
        tvDoctorName.setText("Dr. " + fullName);


        tvTodayAppointmentsCount = findViewById(R.id.tvAppointmentsToday);
        tvTodayAppointmentsCount.setText("0");


        tvCriticalAlerts = findViewById(R.id.tvCriticalAlerts);
        tvCriticalAlerts.setText("0");

        tvCriticalAlerts.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorAlertsActivity.class))
        );


        loadTodayAppointmentsCount(doctorId);
        loadCriticalAlertsCount(doctorId);


        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            dsp.edit().clear().apply();
            Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
        });


        findViewById(R.id.cardPatients).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorPatientsActivity.class)));

        findViewById(R.id.cardSchedule).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorScheduleActivity.class)));

        findViewById(R.id.cardHistory).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorHistoryActivity.class)));

        findViewById(R.id.cardSymptoms).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorSymptomsActivity.class)));

        findViewById(R.id.cardChatbot).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId > 0) {
            loadTodayAppointmentsCount(doctorId);
            loadCriticalAlertsCount(doctorId);
        }
    }

    private void loadTodayAppointmentsCount(int doctorId) {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date());

        String url = COUNT_URL + "?doctor_id=" + doctorId + "&day=" + today;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (!json.optBoolean("success", false)) return;
                        int count = json.optInt("count", 0);
                        tvTodayAppointmentsCount.setText(String.valueOf(count));
                    } catch (Exception ignored) { }
                },
                error -> { }
        );

        queue.add(req);
    }

    private void loadCriticalAlertsCount(int doctorId) {
        String url = ALERT_COUNT_URL + "?doctor_id=" + doctorId;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (!json.optBoolean("success", false)) return;
                        int count = json.optInt("count", 0);
                        tvCriticalAlerts.setText(String.valueOf(count));
                    } catch (Exception ignored) { }
                },
                error -> { }
        );
        queue.add(req);
    }
}