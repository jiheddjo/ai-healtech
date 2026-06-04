package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.healthcareapp.adapters.VitalRecordAdapter;
import com.example.healthcareapp.models.VitalRecord;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DoctorHistoryActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_doctor_vitals_history.php");


    private final List<VitalRecord> all = new ArrayList<>();
    private final List<VitalRecord> filtered = new ArrayList<>();

    private VitalRecordAdapter adapter;
    private TextView tvCount;
    private EditText etSearch;

    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_history);

        etSearch = findViewById(R.id.etSearch);
        tvCount = findViewById(R.id.tvCount);
        ListView listHistory = findViewById(R.id.listHistory);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }


        adapter = new VitalRecordAdapter(this, filtered, record -> {
            if (record.patientId == null || record.patientId.trim().isEmpty()) {
                Toast.makeText(this, "patientId vide (vérifie l'API history)", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(DoctorHistoryActivity.this, DoctorPatientDetailsActivity.class);
            i.putExtra("patient_id", record.patientId);
            startActivity(i);
        });

        listHistory.setAdapter(adapter);
        updateCount();


        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
        });


        loadHistory(doctorId);


        listHistory.setOnItemClickListener((parent, view, position, id) -> {
            VitalRecord r = filtered.get(position);
            Toast.makeText(this, r.patientName + " - " + r.date, Toast.LENGTH_SHORT).show();
        });
    }

    private void loadHistory(int doctorId) {
        String url = API_URL + "?doctor_id=" + doctorId;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (!json.optBoolean("success", false)) {
                            toast(json.optString("message", "Erreur API"));
                            return;
                        }

                        JSONArray arr = json.optJSONArray("history");
                        all.clear();

                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);

                                String vitalId = o.optString("vital_id", "");
                                String patientId = o.optString("patient_id", "");

                                String first = o.optString("first_name", "");
                                String second = o.optString("second_name", "");
                                String patientName = (first + " " + second).trim();
                                if (patientName.isEmpty()) patientName = "—";

                                String date = o.optString("date", "—");
                                String time = o.optString("time", "");
                                String dateTime = (date + " " + time).trim();

                                String bp = o.optString("blood_pressure", "—");
                                String oxygen = o.optString("oxygen", "—") + "%";
                                String temp = o.optString("temperture", "—") + "°C"; // ⚠️ temperture
                                String hr = o.optString("heart_rate", "—") + " bpm";

                                VitalRecord r = new VitalRecord(vitalId, patientName, dateTime, bp, oxygen, temp, hr);
                                r.patientId = patientId; // ✅ indispensable pour la redirection

                                all.add(r);
                            }
                        }

                        filter(etSearch.getText() != null ? etSearch.getText().toString() : "");

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );

        queue.add(req);
    }

    private void filter(String q) {
        String query = q == null ? "" : q.trim().toLowerCase();

        filtered.clear();

        if (query.isEmpty()) {
            filtered.addAll(all);
        } else {
            for (VitalRecord r : all) {
                boolean match =
                        (r.patientName != null && r.patientName.toLowerCase().contains(query)) ||
                                (r.date != null && r.date.toLowerCase().contains(query)) ||
                                (r.id != null && r.id.toLowerCase().contains(query)) ||
                                (r.patientId != null && r.patientId.toLowerCase().contains(query));

                if (match) filtered.add(r);
            }
        }

        adapter.notifyDataSetChanged();
        updateCount();
    }

    private void updateCount() {
        tvCount.setText("Total: " + filtered.size());
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}