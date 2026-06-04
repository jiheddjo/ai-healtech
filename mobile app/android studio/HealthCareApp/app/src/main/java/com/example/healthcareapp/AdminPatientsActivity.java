package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.StringRequest;
import org.json.*;
import java.util.*;
import com.android.volley.toolbox.Volley;

public class AdminPatientsActivity extends AppCompatActivity {

    ListView listView;
    Button btnAddPatient;
    ArrayList<Patient> patients = new ArrayList<>();
    PatientAdminAdapter adapter;

*

    static final String PATIENTS_LIST_URL = ApiConfig.getApiUrl("connection/patients_list.php");

    static final String PATIENT_DELETE_URL = ApiConfig.getApiUrl("connection/patient_delete.php");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_patients);

        listView = findViewById(R.id.listPatients);
        btnAddPatient = findViewById(R.id.btnAddPatient);

        adapter = new PatientAdminAdapter(this, patients, new PatientAdminAdapter.PatientActionListener() {
            @Override
            public void onEdit(Patient patient) {
                Intent i = new Intent(AdminPatientsActivity.this, PatientFormActivity.class);
                i.putExtra("patient", patient);
                startActivity(i);
            }
            @Override
            public void onDelete(Patient patient) {
                new AlertDialog.Builder(AdminPatientsActivity.this)
                        .setTitle("Supprimer le patient")
                        .setMessage("Supprimer " + patient.firstName + " " + patient.secondName + " ?")
                        .setPositiveButton("Oui", (d,w) -> deletePatient(patient.nationalId))
                        .setNegativeButton("Non", null)
                        .show();
            }
        });
        listView.setAdapter(adapter);

        btnAddPatient.setOnClickListener(v -> startActivity(new Intent(this, PatientFormActivity.class)));
    }

    @Override protected void onResume() {
        super.onResume();
        loadPatients();
    }

    private void loadPatients() {
        patients.clear();
        StringRequest req = new StringRequest(Request.Method.GET, PATIENTS_LIST_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray arr = json.getJSONArray("patients");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            patients.add(new Patient(
                                    o.optString("national_id"),
                                    o.optString("first_name"),
                                    o.optString("second_name"),
                                    o.optString("email"),
                                    o.optString("password"),
                                    o.optString("gender"),
                                    o.optString("birthdate"),
                                    o.optString("weight"),
                                    o.optString("height"),
                                    o.optString("doctor_id"),
                                    o.optString("first_emergency_number"),
                                    o.optString("second_emergency_number"),
                                    o.optString("blood_type"),
                                    o.optString("blood_pressure"),
                                    o.optString("pregnant"),
                                    o.optString("liver"),
                                    o.optString("diabetes")
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) { Toast.makeText(this, "Erreur: "+e.getMessage(), Toast.LENGTH_SHORT).show(); }
                },
                error -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(this).add(req);
    }

    private void deletePatient(String nationalId) {
        StringRequest req = new StringRequest(Request.Method.POST, PATIENT_DELETE_URL,
                response -> {
                    loadPatients();
                    Toast.makeText(this, "Patient supprimé", Toast.LENGTH_SHORT).show();
                }, error -> Toast.makeText(this, "Erreur suppression", Toast.LENGTH_SHORT).show()
        ) {
            @Override protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>(); p.put("national_id", nationalId); return p;}
        };
        Volley.newRequestQueue(this).add(req);
    }
}