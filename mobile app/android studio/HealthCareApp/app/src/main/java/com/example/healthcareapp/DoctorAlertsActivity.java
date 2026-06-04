package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;
import android.graphics.Typeface;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class DoctorAlertsActivity extends AppCompatActivity {
    private LinearLayout alertsContainer;

    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_alerts);

        alertsContainer = findViewById(R.id.alertsContainer);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        loadAlertsList(doctorId);
    }

    private void loadAlertsList(int doctorId) {
        String url = ApiConfig.getApiUrl("connection/get_alerts.php?doctor_id=" + doctorId);
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray arr = json.optJSONArray("result");
                        alertsContainer.removeAllViews();

                        if (arr == null || arr.length() == 0) {
                            TextView tv = new TextView(this);
                            tv.setText("Aucune alerte critique trouvée.");
                            tv.setPadding(16, 32, 16, 32);
                            tv.setGravity(Gravity.CENTER_HORIZONTAL);
                            tv.setTextSize(16);
                            alertsContainer.addView(tv);
                            return;
                        }

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject a = arr.getJSONObject(i);
                            String patient = a.optString("patient", "");
                            String type = a.optString("type", "");
                            String valeur = a.optString("valeur", "");
                            String date = a.optString("date", "");
                            String status = a.optString("status", "");

                            // Bloc alerte individuelle
                            TextView tv = new TextView(this);
                            tv.setText(
                                    "👤 Patient : " + patient +
                                            "\n⚠️ Type : " + type +
                                            "\nValeur : " + valeur +
                                            "\n📅 Date : " + date
                            );
                            tv.setTextSize(16);
                            tv.setTypeface(Typeface.DEFAULT_BOLD);
                            tv.setPadding(24, 24, 24, 24);
                            tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
                            tv.setLayoutParams(new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT));
                            tv.setGravity(Gravity.START);
                            tv.setTextColor(getResources().getColor(android.R.color.black, getTheme()));
                            alertsContainer.addView(tv);
                        }
                    } catch(Exception e) {
                        Toast.makeText(this, "Erreur analyse JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Toast.makeText(this, "Erreur réseau: " + error.toString(), Toast.LENGTH_SHORT).show();
        }
        );
        queue.add(req);
    }
}