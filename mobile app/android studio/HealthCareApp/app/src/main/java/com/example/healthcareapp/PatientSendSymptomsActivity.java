package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class PatientSendSymptomsActivity extends AppCompatActivity {

    private static final String API_URL =
            ApiConfig.getApiUrl("connection/add_patient_symptoms.php");

    private RadioGroup rgStomachUlcer, rgHeartBurn, rgVomiting, rgNausea, rgDiarrhea, rgIncontinence,
            rgBloating, rgConstipation, rgBleeding, rgCough, rgSneezing, rgStuffyNose,
            rgSoreThroat, rgBreathlessness, rgHeadache, rgDizziness, rgBodyAches, rgSkinIrritation;

    private Button btnSendSymptoms;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_send_symptoms);

        rgStomachUlcer = findViewById(R.id.rgStomachUlcer);
        rgHeartBurn = findViewById(R.id.rgHeartBurn);
        rgVomiting = findViewById(R.id.rgVomiting);
        rgNausea = findViewById(R.id.rgNausea);
        rgDiarrhea = findViewById(R.id.rgDiarrhea);
        rgIncontinence = findViewById(R.id.rgIncontinence);
        rgBloating = findViewById(R.id.rgBloating);
        rgConstipation = findViewById(R.id.rgConstipation);
        rgBleeding = findViewById(R.id.rgBleeding);
        rgCough = findViewById(R.id.rgCough);
        rgSneezing = findViewById(R.id.rgSneezing);
        rgStuffyNose = findViewById(R.id.rgStuffyNose);
        rgSoreThroat = findViewById(R.id.rgSoreThroat);
        rgBreathlessness = findViewById(R.id.rgBreathlessness);
        rgHeadache = findViewById(R.id.rgHeadache);
        rgDizziness = findViewById(R.id.rgDizziness);
        rgBodyAches = findViewById(R.id.rgBodyAches);
        rgSkinIrritation = findViewById(R.id.rgSkinIrritation);

        btnSendSymptoms = findViewById(R.id.btnSendSymptoms);

        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        btnSendSymptoms.setOnClickListener(v -> sendSymptoms());
    }

    private void sendSymptoms() {
        SharedPreferences session = getSharedPreferences("session", MODE_PRIVATE);


        String patientId = session.getString("national_id", "");


        String doctorId = session.getString("doctor_id", "");

        if (TextUtils.isEmpty(patientId)) {
            Toast.makeText(this, "Session patient non trouvée (national_id).", Toast.LENGTH_LONG).show();
            return;
        }
        if (TextUtils.isEmpty(doctorId)) {
            Toast.makeText(this, "Session médecin non trouvée (doctor_id).", Toast.LENGTH_LONG).show();
            return;
        }


        Log.e("SYMPTOMS_DEBUG", "patient_id=" + patientId + " doctor_id=" + doctorId);

        final Map<String, String> params = new HashMap<>();
        params.put("stomach_ulcer", getReponseOuiNon(rgStomachUlcer, R.id.rbStomachUlcerOui));
        params.put("heart_burn", getReponseOuiNon(rgHeartBurn, R.id.rbHeartBurnOui));
        params.put("vomiting", getReponseOuiNon(rgVomiting, R.id.rbVomitingOui));
        params.put("nausea", getReponseOuiNon(rgNausea, R.id.rbNauseaOui));
        params.put("diarrhea", getReponseOuiNon(rgDiarrhea, R.id.rbDiarrheaOui));
        params.put("incontinence", getReponseOuiNon(rgIncontinence, R.id.rbIncontinenceOui));
        params.put("bloating", getReponseOuiNon(rgBloating, R.id.rbBloatingOui));
        params.put("constipation", getReponseOuiNon(rgConstipation, R.id.rbConstipationOui));
        params.put("bleeding", getReponseOuiNon(rgBleeding, R.id.rbBleedingOui));
        params.put("cough", getReponseOuiNon(rgCough, R.id.rbCoughOui));
        params.put("sneezing", getReponseOuiNon(rgSneezing, R.id.rbSneezingOui));
        params.put("stuffy_nose", getReponseOuiNon(rgStuffyNose, R.id.rbStuffyNoseOui));
        params.put("sore_throat", getReponseOuiNon(rgSoreThroat, R.id.rbSoreThroatOui));
        params.put("breathlessness", getReponseOuiNon(rgBreathlessness, R.id.rbBreathlessnessOui));
        params.put("headache", getReponseOuiNon(rgHeadache, R.id.rbHeadacheOui));
        params.put("dizziness", getReponseOuiNon(rgDizziness, R.id.rbDizzinessOui));

        params.put("body_ahes", getReponseOuiNon(rgBodyAches, R.id.rbBodyAchesOui));
        params.put("skin_irritation", getReponseOuiNon(rgSkinIrritation, R.id.rbSkinIrritationOui));


        params.put("patient_id", patientId);
        params.put("doctor_id", doctorId);

        btnSendSymptoms.setEnabled(false);

        StringRequest req = new StringRequest(
                Request.Method.POST,
                API_URL,
                response -> {
                    btnSendSymptoms.setEnabled(true);


                    Log.e("SYMPTOMS_RAW", response);

                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success", false)) {
                            Toast.makeText(this, "Symptômes envoyés.", Toast.LENGTH_SHORT).show();
                            resetFields();
                        } else {
                            Toast.makeText(this, json.optString("message", "Erreur serveur"), Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {

                        Toast.makeText(this, "Réponse NON JSON: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnSendSymptoms.setEnabled(true);

                    String body = "";
                    int code = -1;
                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode;
                        if (error.networkResponse.data != null) {
                            body = new String(error.networkResponse.data);
                        }
                    }

                    Log.e("SYMPTOMS_ERR", "status=" + code + " body=" + body, error);
                    Toast.makeText(this, "Erreur serveur (" + code + "): " + body, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                return params;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }

    private String getReponseOuiNon(RadioGroup rg, int idOui) {
        int checkedId = rg.getCheckedRadioButtonId();
        return (checkedId == idOui) ? "Oui" : "Non";
    }

    private void resetFields() {
        rgStomachUlcer.check(R.id.rbStomachUlcerNon);
        rgHeartBurn.check(R.id.rbHeartBurnNon);
        rgVomiting.check(R.id.rbVomitingNon);
        rgNausea.check(R.id.rbNauseaNon);
        rgDiarrhea.check(R.id.rbDiarrheaNon);
        rgIncontinence.check(R.id.rbIncontinenceNon);
        rgBloating.check(R.id.rbBloatingNon);
        rgConstipation.check(R.id.rbConstipationNon);
        rgBleeding.check(R.id.rbBleedingNon);
        rgCough.check(R.id.rbCoughNon);
        rgSneezing.check(R.id.rbSneezingNon);
        rgStuffyNose.check(R.id.rbStuffyNoseNon);
        rgSoreThroat.check(R.id.rbSoreThroatNon);
        rgBreathlessness.check(R.id.rbBreathlessnessNon);
        rgHeadache.check(R.id.rbHeadacheNon);
        rgDizziness.check(R.id.rbDizzinessNon);
        rgBodyAches.check(R.id.rbBodyAchesNon);
        rgSkinIrritation.check(R.id.rbSkinIrritationNon);
    }
}