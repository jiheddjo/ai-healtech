package com.example.healthcareapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.*;

public class PatientAppointmentsActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private Button btnBookAppointment;
    private LinearLayout listContainer;
    private static final String CREATE_URL =
            ApiConfig.getApiUrl("connection/create_patient_appointment.php");
    private static final String LIST_URL =
            ApiConfig.getApiUrl("connection/get_patient_appointments.php");
    private static final String DELETE_URL =
            ApiConfig.getApiUrl("connection/delete_patient_appointment.php");
    private static final String AVAILABILITY_URL_BASE =
            ApiConfig.getApiUrl("connection/get_doctor_availability.php?doctor_id=");


    private String doctorId;
    private String doctorName = "Docteur";


    private ArrayList<DoctorAvailability> lastLoadedAvailabilities = new ArrayList<>();


    public static class DoctorAvailability {
        public String day, start, end;
        DoctorAvailability(String day, String start, String end) {
            this.day = day; this.start = start; this.end = end;
        }
    }
    public interface OnAvailabilityLoaded {
        void onLoaded(ArrayList<DoctorAvailability> availabilities);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_appointments);

        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        listContainer = findViewById(R.id.listContainer);
        bottomNav = findViewById(R.id.bottomNav);


        doctorId = getSharedPreferences("session", MODE_PRIVATE).getString("doctor_id", "");
        if (doctorId.isEmpty()) {
            toast("Aucun médecin associé à votre compte.");
            btnBookAppointment.setEnabled(false);
        } else {
            btnBookAppointment.setEnabled(true);
            btnBookAppointment.setAlpha(1f);
        }



        btnBookAppointment.setOnClickListener(v -> showCreateAppointmentDialog());
        loadAppointments();

        bottomNav.setSelectedItemId(R.id.nav_appointments);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, PatientHomeActivity.class)); finish(); return true;
            } else if (id == R.id.nav_appointments) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, PatientProfileActivity.class)); return true;
            } else if (id == R.id.nav_nearest_hospital) {
                android.net.Uri gmmIntentUri = android.net.Uri.parse("geo:0,0?q=nearest hospital");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, "Google Maps non installé", Toast.LENGTH_LONG).show();
                }
                return true;
            } else if (id == R.id.nav_chatbot) {
                startActivity(new Intent(this, MainActivity.class)); return true;
            }
            return false;
        });
    }


    private void loadAppointments() {
        String firstName = getSharedPreferences("session", MODE_PRIVATE).getString("first_name", "").trim();
        String secondName = getSharedPreferences("session", MODE_PRIVATE).getString("second_name", "").trim();

        if (firstName.isEmpty() || secondName.isEmpty()) {
            toast("Nom/patient manquant (reconnecte-toi)");
            return;
        }

        String url = LIST_URL
                + "?first_name=" + android.net.Uri.encode(firstName)
                + "&second_name=" + android.net.Uri.encode(secondName);

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest req = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONArray arr = json.optJSONArray("result");
                        listContainer.removeAllViews();
                        if (arr == null || arr.length() == 0) {
                            listContainer.addView(makeEmptyView("Aucun rendez-vous."));
                            return;
                        }
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject a = arr.getJSONObject(i);
                            int appointmentId = a.optInt("id", 0);
                            String doctorName = a.optString("doctor_name", "Docteur").trim();
                            String date = a.optString("date", "").trim();
                            String time = a.optString("time", "").trim();
                            int doctorIdResp = a.optInt("doctor_id", 0);

                            listContainer.addView(makeAppointmentCard(appointmentId, doctorName, doctorIdResp, date, time));
                            listContainer.addView(space(12));
                        }
                    } catch (Exception e) {
                        toast("Réponse RDV invalide: " + e.getMessage());
                    }
                }, error -> toast("Erreur réseau RDV: " + error.toString()));

        queue.add(req);
    }

    private View makeEmptyView(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setPadding(dp(8), dp(24), dp(8), dp(24));
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        return tv;
    }
    private View space(int dp) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(dp)));
        return v;
    }
    private MaterialCardView makeAppointmentCard(int appointmentId, String doctorName, int doctorId, String date, String time) {
        boolean isPast = isPastAppointment(date, time);

        MaterialCardView card = new MaterialCardView(this);
        card.setCardElevation(2f);
        card.setRadius(dp(18));
        card.setCardBackgroundColor(getResources().getColor(R.color.card_bg, getTheme()));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        card.setLayoutParams(cardParams);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView tvDoctor = new TextView(this);
        tvDoctor.setText("Dr. " + doctorName);
        tvDoctor.setTextSize(15);
        tvDoctor.setTypeface(tvDoctor.getTypeface(), Typeface.BOLD);

        TextView tvDate = new TextView(this);
        tvDate.setText(date + " • " + time);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(isPast ? "Passé" : "À venir");
        tvStatus.setTextColor(Color.WHITE);
        tvStatus.setTypeface(tvStatus.getTypeface(), Typeface.BOLD);
        tvStatus.setPadding(dp(10), dp(6), dp(10), dp(6));
        tvStatus.setBackgroundColor(isPast ? Color.parseColor("#D32F2F") : Color.parseColor("#2E7D32"));

        TextView tvInfo = new TextView(this);
        tvInfo.setText("Doctor ID: " + doctorId);

        Button btnCancel = new Button(this);
        btnCancel.setText("Annuler");
        btnCancel.setEnabled(!isPast);
        btnCancel.setAlpha(isPast ? 0.5f : 1f);
        btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Annuler le rendez-vous")
                    .setMessage("Supprimer ce rendez-vous ?")
                    .setPositiveButton("Oui", (d, which) -> deleteAppointment(appointmentId))
                    .setNegativeButton("Non", null)
                    .show();
        });

        inner.addView(tvDoctor);
        inner.addView(space(6));
        inner.addView(tvDate);
        inner.addView(space(8));
        inner.addView(tvStatus);
        inner.addView(space(8));
        inner.addView(tvInfo);
        inner.addView(space(12));
        inner.addView(btnCancel);

        card.addView(inner);
        return card;
    }
    private int dp(int dp) { return (int) (dp * getResources().getDisplayMetrics().density); }
    private boolean isPastAppointment(String date, String time) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
            Date appt = sdf.parse(date + " " + time);
            return appt != null && appt.before(new Date());
        } catch (Exception e) { return false; }
    }
    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }


    private void showCreateAppointmentDialog() {
        if (doctorId == null || doctorId.isEmpty()) {
            toast("Aucun médecin associé à votre compte.");
            return;
        }
        final String[] selectedDate = {""};
        final String[] selectedTime = {""};

        View view = getLayoutInflater().inflate(R.layout.dialog_book_appointment, null);

        LinearLayout llAvailabilities = view.findViewById(R.id.llAvailabilities);
        Button btnPickDate = view.findViewById(R.id.btnPickDate);
        Button btnPickTime = view.findViewById(R.id.btnPickTime);
        TextView tvSummary = view.findViewById(R.id.tvSummary);


        loadDoctorAvailabilities(doctorId, availabilities -> {
            lastLoadedAvailabilities = availabilities;
            displayAvailabilities(availabilities, llAvailabilities);
        });

        Runnable refreshSummary = () -> {
            String date = selectedDate[0].isEmpty() ? "—" : selectedDate[0];
            String time = selectedTime[0].isEmpty() ? "—" : selectedTime[0];
            tvSummary.setText("Sélection : " + date + " • " + time);
        };
        refreshSummary.run();

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (dp, year, month, day) -> {
                selectedDate[0] = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                btnPickDate.setText(selectedDate[0]);
                refreshSummary.run();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (tp, hour, minute) -> {
                selectedTime[0] = String.format(Locale.US, "%02d:%02d:00", hour, minute);
                btnPickTime.setText(selectedTime[0]);
                refreshSummary.run();
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (selectedDate[0].isEmpty()) { toast("Choisis une date !"); return; }
            if (selectedTime[0].isEmpty()) { toast("Choisis une heure !"); return; }

            // Vérification : créneau dispo ?
            if (!isDateTimeInAvailabilities(selectedDate[0], selectedTime[0], lastLoadedAvailabilities)) {
                toast("Votre médecin n'est pas disponible à cette date/horaire.");
                return;
            }

            String firstName = getSharedPreferences("session", MODE_PRIVATE)
                    .getString("first_name", "").trim();
            String secondName = getSharedPreferences("session", MODE_PRIVATE)
                    .getString("second_name", "").trim();

            if (firstName.isEmpty() || secondName.isEmpty()) {
                toast("Nom patient manquant (reconnecte-toi)");
                return;
            }

            createAppointment(firstName, secondName, selectedDate[0], selectedTime[0], doctorId);
            dialog.dismiss();
        });
    }

    private void displayAvailabilities(ArrayList<DoctorAvailability> availabilities, LinearLayout llAvailabilities) {
        llAvailabilities.removeAllViews();
        if (availabilities.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Aucune disponibilité renseignée pour votre médecin.");
            llAvailabilities.addView(tv);
        } else {
            for (DoctorAvailability avail : availabilities) {
                TextView tv = new TextView(this);
                tv.setText(avail.day + " : " + avail.start + " - " + avail.end);
                tv.setPadding(0, 6, 0, 6);
                llAvailabilities.addView(tv);
            }
        }
    }
    private void loadDoctorAvailabilities(String doctorId, OnAvailabilityLoaded callback) {
        String url = AVAILABILITY_URL_BASE + doctorId;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.optBoolean("success", false)) {
                            JSONArray arr = json.optJSONArray("availability");
                            ArrayList<DoctorAvailability> availabilities = new ArrayList<>();
                            if (arr != null) {
                                for (int i = 0; i < arr.length(); i++) {
                                    JSONObject obj = arr.getJSONObject(i);
                                    availabilities.add(new DoctorAvailability(
                                            obj.optString("day"),
                                            obj.optString("start"),
                                            obj.optString("end")
                                    ));
                                }
                            }
                            callback.onLoaded(availabilities);
                        } else {
                            callback.onLoaded(new ArrayList<>());
                        }
                    } catch (Exception e) { callback.onLoaded(new ArrayList<>());}
                },
                error -> callback.onLoaded(new ArrayList<>())
        );
        queue.add(req);
    }

    private boolean isDateTimeInAvailabilities(String dateStr, String timeStr, ArrayList<DoctorAvailability> availabilities) {
        try {
            SimpleDateFormat sdfDay = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = sdfDay.parse(dateStr);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            String[] days = {"Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};
            String dayName = days[calendar.get(Calendar.DAY_OF_WEEK) - 1];
            for (DoctorAvailability avail : availabilities) {
                if (avail.day.equalsIgnoreCase(dayName)) {
                    if (isTimeInInterval(timeStr, avail.start, avail.end)) {
                        return true;
                    }
                }
            }
        } catch(Exception ignored) {}
        return false;
    }
    private boolean isTimeInInterval(String time, String start, String end) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.US);
            Date _t = sdf.parse(time);
            Date _start = sdf.parse(start);
            Date _end = sdf.parse(end);
            return _t != null && _start != null && _end != null &&
                    !_t.before(_start) && !_t.after(_end);
        } catch(Exception ignored) {}
        return false;
    }

    private void createAppointment(String firstName, String secondName, String date, String time, String doctorId) {
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                CREATE_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", success ? "Rendez-vous créé" : "Erreur");
                        toast(message);
                        if (success) loadAppointments();
                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau: " + error.toString())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("first_name", firstName);
                params.put("second_name", secondName);
                params.put("date", date);
                params.put("time", time);
                params.put("doctor_id", doctorId);
                return params;
            }
        };
        queue.add(request);
    }

    private void deleteAppointment(int appointmentId) {
        String firstName = getSharedPreferences("session", MODE_PRIVATE).getString("first_name", "").trim();
        String secondName = getSharedPreferences("session", MODE_PRIVATE).getString("second_name", "").trim();

        if (firstName.isEmpty() || secondName.isEmpty()) {
            toast("Nom patient manquant (reconnecte-toi)");
            return;
        }
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(
                Request.Method.POST,
                DELETE_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", success ? "Supprimé" : "Erreur");
                        toast(message);
                        if (success) loadAppointments();
                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau: " + error.toString())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("appointment_id", String.valueOf(appointmentId));
                params.put("first_name", firstName);
                params.put("second_name", secondName);
                return params;
            }
        };

        queue.add(request);
    }

}