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

public class DoctorPatientSymptomsActivity extends AppCompatActivity {

    private ImageButton btnBack;


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_patient_symptoms.php");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patient_symptoms);

        ListView list = findViewById(R.id.listSymptoms);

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
                        JSONArray arr = json.optJSONArray("symptoms");
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);

                                String date = o.optString("date", "—");

                                ArrayList<String> s = new ArrayList<>();
                                addIf1(o, "stomach_ulcer", "Stomach ulcer", s);
                                addIf1(o, "heart_burn", "Heart burn", s);
                                addIf1(o, "vomiting", "Vomiting", s);
                                addIf1(o, "nausea", "Nausea", s);
                                addIf1(o, "diarrhea", "Diarrhea", s);
                                addIf1(o, "incontinence", "Incontinence", s);
                                addIf1(o, "bloating", "Bloating", s);
                                addIf1(o, "constipation", "Constipation", s);
                                addIf1(o, "bleeding", "Bleeding", s);
                                addIf1(o, "cough", "Cough", s);
                                addIf1(o, "sneezing", "Sneezing", s);
                                addIf1(o, "stuffy_nose", "Stuffy nose", s);
                                addIf1(o, "sore_throat", "Sore throat", s);
                                addIf1(o, "breathlessness", "Breathlessness", s);
                                addIf1(o, "headache", "Headache", s);
                                addIf1(o, "dizziness", "Dizziness", s);
                                addIf1(o, "body_ahes", "Body aches", s);
                                addIf1(o, "skin_irritation", "Skin irritation", s);

                                String listText = s.isEmpty() ? "No symptoms" : join(", ", s);

                                items.add("Date: " + date + "\n" + listText);
                            }
                        }

                        adapter.notifyDataSetChanged();
                        if (items.isEmpty()) toast("Aucun symptom");

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );

        queue.add(req);
    }

    private static void addIf1(JSONObject o, String key, String label, ArrayList<String> out) {
        String v = o.optString(key, "0");
        if ("1".equals(v)) out.add(label);
    }

    private static String join(String sep, ArrayList<String> arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.size(); i++) {
            if (i > 0) sb.append(sep);
            sb.append(arr.get(i));
        }
        return sb.toString();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}