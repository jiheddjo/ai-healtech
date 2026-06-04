package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.*;
import com.android.volley.toolbox.*;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.button.MaterialButton;

public class DoctorAvailabilityActivity extends AppCompatActivity {


    TextInputEditText
            etMondayStart, etMondayEnd,
            etTuesdayStart, etTuesdayEnd,
            etWednesdayStart, etWednesdayEnd,
            etThursdayStart, etThursdayEnd,
            etFridayStart, etFridayEnd,
            etSaturdayStart, etSaturdayEnd,
            etSundayStart, etSundayEnd;

    MaterialButton btnSave;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_availability);


        etMondayStart = findViewById(R.id.etMondayStart);
        etMondayEnd = findViewById(R.id.etMondayEnd);
        etTuesdayStart = findViewById(R.id.etTuesdayStart);
        etTuesdayEnd = findViewById(R.id.etTuesdayEnd);
        etWednesdayStart = findViewById(R.id.etWednesdayStart);
        etWednesdayEnd = findViewById(R.id.etWednesdayEnd);
        etThursdayStart = findViewById(R.id.etThursdayStart);
        etThursdayEnd = findViewById(R.id.etThursdayEnd);
        etFridayStart = findViewById(R.id.etFridayStart);
        etFridayEnd = findViewById(R.id.etFridayEnd);
        etSaturdayStart = findViewById(R.id.etSaturdayStart);
        etSaturdayEnd = findViewById(R.id.etSaturdayEnd);
        etSundayStart = findViewById(R.id.etSundayStart);
        etSundayEnd = findViewById(R.id.etSundayEnd);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> saveAvailability());
    }

    private void saveAvailability() {
        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            Toast.makeText(this, "Erreur d'identification médecin.", Toast.LENGTH_SHORT).show();
            return;
        }


        JSONArray availabilityArr = new JSONArray();

        addDay(availabilityArr, "Monday", etMondayStart, etMondayEnd);
        addDay(availabilityArr, "Tuesday", etTuesdayStart, etTuesdayEnd);
        addDay(availabilityArr, "Wednesday", etWednesdayStart, etWednesdayEnd);
        addDay(availabilityArr, "Thursday", etThursdayStart, etThursdayEnd);
        addDay(availabilityArr, "Friday", etFridayStart, etFridayEnd);
        addDay(availabilityArr, "Saturday", etSaturdayStart, etSaturdayEnd);
        addDay(availabilityArr, "Sunday", etSundayStart, etSundayEnd);

        // Au moins un jour rempli obligatoire
        if (availabilityArr.length() == 0) {
            Toast.makeText(this, "Veuillez saisir au moins un horaire valable.", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject params = new JSONObject();
        try {
            params.put("doctor_id", doctorId);
            params.put("availability", availabilityArr);
        } catch (Exception ignored) {}

        btnSave.setEnabled(false);

        String url = ApiConfig.getApiUrl("connection/update_doctor_availability.php");

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    btnSave.setEnabled(true);
                    if (response.optBoolean("success", false)) {
                        Toast.makeText(this, "Disponibilités enregistrées !", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Erreur serveur : " + response.optString("message", ""), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur réseau/server.", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(req);
    }


    private void addDay(JSONArray arr, String day, TextInputEditText etStart, TextInputEditText etEnd) {
        String start = etStart.getText().toString().trim();
        String end = etEnd.getText().toString().trim();

        if (!TextUtils.isEmpty(start) && !TextUtils.isEmpty(end)) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("day", day);

                obj.put("start", start.length() == 5 ? start + ":00" : start);
                obj.put("end", end.length() == 5 ? end + ":00" : end);
                arr.put(obj);
            } catch (Exception ignored) {}
        }
    }
}