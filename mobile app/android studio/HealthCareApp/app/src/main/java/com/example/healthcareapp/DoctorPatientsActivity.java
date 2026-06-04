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
import com.example.healthcareapp.adapters.DoctorPatientAdapter;
import com.example.healthcareapp.models.DoctorPatient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DoctorPatientsActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_patients.php");



    private final List<DoctorPatient> all = new ArrayList<>();
    private final List<DoctorPatient> filtered = new ArrayList<>();
    private DoctorPatientAdapter adapter;

    private TextView tvCount;
    private EditText etSearch;

    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patients);

        etSearch = findViewById(R.id.etSearch);
        tvCount = findViewById(R.id.tvCount);
        ListView list = findViewById(R.id.listPatients);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }

        adapter = new DoctorPatientAdapter(this, filtered, patient -> {
            Intent i = new Intent(this, DoctorPatientDetailsActivity.class);
            i.putExtra("patient_id", patient.id); // national_id
            startActivity(i);
        });
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) -> {
            DoctorPatient p = filtered.get(position);
            Toast.makeText(this, "Patient: " + p.name, Toast.LENGTH_SHORT).show();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
        });


        loadPatientsFromApi(doctorId);
    }

    private void loadPatientsFromApi(int doctorId) {
        String url = API_URL + "?doctor_id=" + doctorId;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        if (!success) {
                            toast(json.optString("message", "Erreur API"));
                            return;
                        }

                        JSONArray arr = json.optJSONArray("patients");
                        all.clear();

                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);

                                String patientId = o.optString("patient_id", "");
                                String first = o.optString("first_name", "");
                                String second = o.optString("second_name", "");
                                String blood = o.optString("blood_type", "—");


                                String phone = o.optString("phone", "");
                                if (phone == null || phone.trim().isEmpty()) phone = "—";

                                String name = (first + " " + second).trim();
                                if (name.isEmpty()) name = "—";


                                all.add(new DoctorPatient(patientId, name, 0, blood, phone));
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
        String query = (q == null) ? "" : q.trim().toLowerCase();

        filtered.clear();

        if (query.isEmpty()) {
            filtered.addAll(all);
        } else {
            for (DoctorPatient p : all) {
                boolean match =
                        (p.name != null && p.name.toLowerCase().contains(query)) ||
                                (p.id != null && p.id.toLowerCase().contains(query)) ||
                                (p.phone != null && p.phone.toLowerCase().contains(query));
                if (match) filtered.add(p);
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