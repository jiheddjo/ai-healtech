package com.example.healthcareapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.util.*;

public class AdminDoctorsActivity extends AppCompatActivity {
    ListView listView;
    DoctorAdminAdapter adapter;
    ArrayList<Doctor> doctors = new ArrayList<>();

    static final String DOCTORS_LIST_URL = ApiConfig.getApiUrl("connection/doctors_list.php");

    static final String DOCTOR_DELETE_URL = ApiConfig.getApiUrl("connection/doctors_delete.php");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_doctors);

        listView = findViewById(R.id.listDoctors);
        Button btnAddDoctor = findViewById(R.id.btnAddDoctor);
        adapter = new DoctorAdminAdapter(this, doctors, new DoctorAdminAdapter.DoctorActionListener() {
            @Override
            public void onEdit(Doctor doctor) {
                Intent i = new Intent(AdminDoctorsActivity.this, DoctorFormActivity.class);
                i.putExtra("doctor", doctor);
                startActivity(i);
            }
            @Override
            public void onDelete(Doctor doctor) {
                new AlertDialog.Builder(AdminDoctorsActivity.this)
                        .setTitle("Supprimer médecin")
                        .setMessage("Supprimer Dr. " + doctor.fristName + " ?")
                        .setPositiveButton("Oui", (d,w) -> deleteDoctor(doctor.doctorId))
                        .setNegativeButton("Non", null)
                        .show();
            }
        });
        listView.setAdapter(adapter);
        btnAddDoctor.setOnClickListener(v -> startActivity(new Intent(this, DoctorFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDoctors();
    }

    private void loadDoctors() {
        doctors.clear();
        StringRequest req = new StringRequest(Request.Method.GET, DOCTORS_LIST_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray arr = json.getJSONArray("doctors");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            doctors.add(new Doctor(
                                    o.optString("doctor_id"),
                                    o.optString("frist_name"),
                                    o.optString("second_name"),
                                    o.optString("email"),
                                    o.optString("password"),
                                    o.optString("medical_id"),
                                    o.optString("hospital_clinic_id")
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) { Toast.makeText(this, "Erreur: "+e.getMessage(), Toast.LENGTH_SHORT).show(); }
                },
                error -> Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(this).add(req);
    }
    private void deleteDoctor(String doctorId) {
        StringRequest req = new StringRequest(Request.Method.POST, DOCTOR_DELETE_URL,
                response -> {
                    loadDoctors();
                    Toast.makeText(this, "Médecin supprimé", Toast.LENGTH_SHORT).show();
                }, error -> Toast.makeText(this, "Erreur suppression", Toast.LENGTH_SHORT).show()
        ) {
            @Override protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>(); p.put("doctor_id", doctorId); return p;}
        };
        Volley.newRequestQueue(this).add(req);
    }
}