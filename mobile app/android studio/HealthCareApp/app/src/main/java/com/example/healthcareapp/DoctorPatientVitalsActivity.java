package com.example.healthcareapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class DoctorPatientVitalsActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_patient_vitals.php");

    private ImageButton btnBack;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patient_vitals);

        ListView list = findViewById(R.id.listVitals);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        String patientId = getIntent().getStringExtra("patient_id");
        if (patientId == null || patientId.trim().isEmpty()) {
            toast("patient_id manquant");
            finish();
            return;
        }

        ArrayList<String> items = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        list.setAdapter(adapter);

        String url = API_URL + "?patient_id=" + patientId.trim();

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

                        items.clear();
                        JSONArray arr = json.optJSONArray("vitals");
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);
                                String line =
                                        "Date: " + o.optString("date", "—") + " " + o.optString("time", "") +
                                                "\nTemp: " + o.optString("temperture", "—") +
                                                " | O2: " + o.optString("oxygen", "—") +
                                                " | HR: " + o.optString("heart_rate", "—");
                                items.add(line);
                            }
                        }

                        adapter.notifyDataSetChanged();

                        if (items.isEmpty()) toast("Aucune vitals");

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );

        queue.add(req);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}