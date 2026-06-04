package com.example.healthcareapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.healthcareapp.adapters.DoctorAppointmentAdapter;
import com.example.healthcareapp.models.DoctorAppointment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DoctorScheduleActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_doctor_appointments.php");


    private final Calendar selectedDate = Calendar.getInstance();


    private final List<DoctorAppointment> data = new ArrayList<>();


    private final List<ApiAppointment> allFromApi = new ArrayList<>();

    private TextView tvDate;
    private ImageButton btnBack;
    private DoctorAppointmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_schedule);


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        int doctorId = dsp.getInt("doctor_id", 0);
        if (doctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }

        tvDate = findViewById(R.id.tvDate);
        Button btnChangeDate = findViewById(R.id.btnChangeDate);
        ListView listAppointments = findViewById(R.id.listAppointments);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        adapter = new DoctorAppointmentAdapter(this, data, appointment -> {

            Intent i = new Intent(this, DoctorAppointmentDetailsActivity.class);
            i.putExtra("appointment_id", appointment.id);
            startActivity(i);
        });
        listAppointments.setAdapter(adapter);

        setDateText();


        loadAppointmentsFromApi(doctorId);

        btnChangeDate.setOnClickListener(v -> openDatePicker());
    }

    private void openDatePicker() {
        int y = selectedDate.get(Calendar.YEAR);
        int m = selectedDate.get(Calendar.MONTH);
        int d = selectedDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    setDateText();
                    applyDateFilter();
                },
                y, m, d
        );
        dialog.show();
    }

    private void setDateText() {
        tvDate.setText(getSelectedDateYMD());
    }

    private String getSelectedDateYMD() {
        int y = selectedDate.get(Calendar.YEAR);
        int m = selectedDate.get(Calendar.MONTH) + 1;
        int d = selectedDate.get(Calendar.DAY_OF_MONTH);
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m, d);
    }

    private void loadAppointmentsFromApi(int doctorId) {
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

                        JSONArray arr = json.optJSONArray("appointments");
                        allFromApi.clear();

                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);

                                String id = o.optString("id", "");
                                String first = o.optString("first_name", "");
                                String second = o.optString("second_name", "");
                                String date = o.optString("date", "");   // YYYY-MM-DD
                                String time = o.optString("time", "");   // HH:MM:SS

                                allFromApi.add(new ApiAppointment(id, first, second, date, time));
                            }
                        }

                        applyDateFilter();

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> {
                    String body = "";
                    int code = -1;
                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode;
                        if (error.networkResponse.data != null) body = new String(error.networkResponse.data);
                    }
                    toast("Erreur réseau HTTP=" + code + " " + body);
                }
        );

        queue.add(req);
    }


    private void applyDateFilter() {
        String selectedYMD = getSelectedDateYMD();
        data.clear();

        for (ApiAppointment a : allFromApi) {
            if (selectedYMD.equals(a.date)) {

                String patientName = (a.firstName + " " + a.secondName).trim();


                String timeDisplay = a.time;
                if (timeDisplay != null && timeDisplay.length() >= 5) {
                    timeDisplay = timeDisplay.substring(0, 5);
                }


                String type = "Consultation";
                String status = "En attente";

                data.add(new DoctorAppointment(a.id, patientName, timeDisplay, type, status));
            }
        }

        adapter.notifyDataSetChanged();

        if (data.isEmpty()) {
            toast("Aucun rendez-vous pour " + selectedYMD);
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }


    static class ApiAppointment {
        final String id;
        final String firstName;
        final String secondName;
        final String date;
        final String time;

        ApiAppointment(String id, String firstName, String secondName, String date, String time) {
            this.id = id;
            this.firstName = firstName;
            this.secondName = secondName;
            this.date = date;
            this.time = time;
        }
    }
}