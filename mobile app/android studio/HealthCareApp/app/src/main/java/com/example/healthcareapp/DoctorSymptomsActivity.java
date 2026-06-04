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
import com.example.healthcareapp.adapters.SymptomRecordAdapter;
import com.example.healthcareapp.models.SymptomRecord;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DoctorSymptomsActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_doctor_symptoms_history.php");


    private final List<SymptomRecord> all = new ArrayList<>();
    private final List<SymptomRecord> filtered = new ArrayList<>();

    private SymptomRecordAdapter adapter;
    private TextView tvCount;
    private EditText etSearch;

    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_symptoms);

        etSearch = findViewById(R.id.etSearch);
        tvCount = findViewById(R.id.tvCount);
        ListView list = findViewById(R.id.listSymptoms);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }


        filtered.addAll(all);
        adapter = new SymptomRecordAdapter(this, filtered, record -> {
            Intent i = new Intent(DoctorSymptomsActivity.this, DoctorSymptomsDetailsActivity.class);


            i.putExtra("record_id", record.id);
            i.putExtra("patient_name", record.patientName);
            i.putExtra("date", record.date);
            i.putExtra("symptoms", record.symptoms);
            i.putExtra("severity", record.severity);

            startActivity(i);
        });
        list.setAdapter(adapter);
        updateCount();


        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
        });


        loadSymptomsHistory(doctorId);


        list.setOnItemClickListener((parent, view, position, id) -> {
            SymptomRecord r = filtered.get(position);
            Toast.makeText(this, r.patientName + " - " + r.severity, Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSymptomsHistory(int doctorId) {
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


                                String patientId = o.optString("patient_id", "");
                                String first = o.optString("first_name", "");
                                String second = o.optString("second_name", "");
                                String patientName = (first + " " + second).trim();
                                if (patientName.isEmpty()) patientName = "—";

                                String date = o.optString("date", "—");


                                String symptomsText = buildSymptomsText(o);


                                int count = countSymptoms(o);
                                String severity = severityFromCount(count);


                                SymptomRecord r = new SymptomRecord(
                                        "#S-" + patientId + "-" + date,
                                        patientName,
                                        date,
                                        symptomsText,
                                        severity
                                );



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

    private String buildSymptomsText(JSONObject o) {
        StringBuilder sb = new StringBuilder();

        addIfTrue(sb, o, "stomach_ulcer", "Stomach ulcer");
        addIfTrue(sb, o, "heart_burn", "Heart burn");
        addIfTrue(sb, o, "vomiting", "Vomiting");
        addIfTrue(sb, o, "nausea", "Nausea");
        addIfTrue(sb, o, "diarrhea", "Diarrhea");

        addIfTrue(sb, o, "incontinence", "Incontinence");
        addIfTrue(sb, o, "bloating", "Bloating");
        addIfTrue(sb, o, "constipation", "Constipation");
        addIfTrue(sb, o, "bleeding", "Bleeding");

        addIfTrue(sb, o, "cough", "Cough");
        addIfTrue(sb, o, "sneezing", "Sneezing");
        addIfTrue(sb, o, "stuffy_nose", "Stuffy nose");
        addIfTrue(sb, o, "sore_throat", "Sore throat");

        addIfTrue(sb, o, "breathlessness", "Breathlessness");
        addIfTrue(sb, o, "headache", "Headache");
        addIfTrue(sb, o, "dizziness", "Dizziness");
        addIfTrue(sb, o, "body_ahes", "Body aches");
        addIfTrue(sb, o, "skin_irritation", "Skin irritation");

        return sb.length() == 0 ? "Aucun symptôme déclaré" : sb.toString();
    }

    private void addIfTrue(StringBuilder sb, JSONObject o, String key, String label) {
        String v = o.optString(key, "0");
        boolean isTrue = "1".equals(v) || "true".equalsIgnoreCase(v);

        if (isTrue) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(label);
        }
    }

    private int countSymptoms(JSONObject o) {
        String[] keys = new String[] {
                "stomach_ulcer","heart_burn","vomiting","nausea","diarrhea",
                "incontinence","bloating","constipation","bleeding",
                "cough","sneezing","stuffy_nose","sore_throat",
                "breathlessness","headache","dizziness","body_ahes","skin_irritation"
        };

        int c = 0;
        for (String k : keys) {
            String v = o.optString(k, "0");
            if ("1".equals(v) || "true".equalsIgnoreCase(v)) c++;
        }
        return c;
    }

    private String severityFromCount(int c) {
        if (c <= 1) return "Légère";
        if (c <= 3) return "Modérée";
        return "Sévère";
    }

    private void filter(String q) {
        String query = q == null ? "" : q.trim().toLowerCase();

        filtered.clear();

        if (query.isEmpty()) {
            filtered.addAll(all);
        } else {
            for (SymptomRecord r : all) {
                boolean match =
                        (r.patientName != null && r.patientName.toLowerCase().contains(query)) ||
                                (r.symptoms != null && r.symptoms.toLowerCase().contains(query)) ||
                                (r.date != null && r.date.toLowerCase().contains(query)) ||
                                (r.id != null && r.id.toLowerCase().contains(query));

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