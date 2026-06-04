package com.example.healthcareapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class DoctorAppointmentDetailsActivity extends AppCompatActivity {


    private static final String API_URL =
            ApiConfig.getApiUrl("connection/get_appointment_details.php");


    private TextView tvPatient, tvDate, tvTime, tvId, tvType, tvStatus, tvJitsiLink;
    private Button btnJoinWebView, btnJoinBrowser;

    private ImageButton btnBack;
    private WebView webViewJitsi;


    private String currentAppointmentId = "";
    private int currentDoctorId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_appointment_details);


        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        currentDoctorId = dsp.getInt("doctor_id", 0);
        if (currentDoctorId <= 0) {
            startActivity(new Intent(this, DoctorLoginActivity.class));
            finish();
            return;
        }

        // Bind views détails
        tvPatient   = findViewById(R.id.tvPatient);
        tvDate      = findViewById(R.id.tvDate);
        tvTime      = findViewById(R.id.tvTime);
        tvId        = findViewById(R.id.tvId);
        tvType      = findViewById(R.id.tvType);
        tvStatus    = findViewById(R.id.tvStatus);

        // Bind views Jitsi
        tvJitsiLink    = findViewById(R.id.tvJitsiLink);
        btnJoinWebView = findViewById(R.id.btnJoinWebView);
        btnJoinBrowser = findViewById(R.id.btnJoinBrowser);
        webViewJitsi   = findViewById(R.id.webViewJitsi);

        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());


        tvPatient.setText("—");
        tvDate.setText("—");
        tvTime.setText("—");
        tvId.setText("—");
        tvType.setText("Consultation");
        tvStatus.setText("En attente");


        btnJoinWebView.setEnabled(false);
        btnJoinBrowser.setEnabled(false);
        btnJoinWebView.setAlpha(0.5f);
        btnJoinBrowser.setAlpha(0.5f);

        String appointmentId = getIntent().getStringExtra("appointment_id");
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            toast("appointment_id manquant");
            finish();
            return;
        }

        currentAppointmentId = appointmentId.trim();
        tvId.setText(currentAppointmentId);
        loadDetailsFromApi(currentAppointmentId);
    }

    private void loadDetailsFromApi(String appointmentId) {
        String url = API_URL + "?id=" + appointmentId;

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

                        JSONObject a = json.optJSONObject("appointment");
                        if (a == null) {
                            toast("Données RDV manquantes");
                            return;
                        }

                        String id     = String.valueOf(a.optInt("id", 0));
                        String first  = a.optString("first_name", "");
                        String second = a.optString("second_name", "");
                        String date   = a.optString("date", "—");
                        String time   = a.optString("time", "—");

                        String patientName = (first + " " + second).trim();
                        if (patientName.isEmpty()) patientName = "—";

                        if (time.length() >= 5) time = time.substring(0, 5);

                        tvId.setText(id);
                        tvPatient.setText(patientName);
                        tvDate.setText(date);
                        tvTime.setText(time);


                        setupJitsiSection();

                    } catch (Exception e) {
                        toast("Réponse invalide: " + e.getMessage());
                    }
                },
                error -> toast("Erreur réseau")
        );

        queue.add(req);
    }



    private void setupJitsiSection() {


        String roomName = "consult-doc" + currentDoctorId
                + "-appt" + currentAppointmentId;

        String jitsiUrl = "https://meet.jit.si/" + roomName;

        /
        tvJitsiLink.setText(jitsiUrl);


        btnJoinWebView.setEnabled(true);
        btnJoinBrowser.setEnabled(true);
        btnJoinWebView.setAlpha(1f);
        btnJoinBrowser.setAlpha(1f);


        btnJoinWebView.setOnClickListener(v -> loadJitsiInWebView(roomName));


        btnJoinBrowser.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(jitsiUrl));
            startActivity(intent);
        });
    }

    private void loadJitsiInWebView(String roomName) {

        SharedPreferences dsp = getSharedPreferences("doctor_session", MODE_PRIVATE);
        String doctorName = dsp.getString("doctor_name", "Docteur");


        webViewJitsi.setVisibility(android.view.View.VISIBLE);
        findViewById(R.id.scrollContent).setVisibility(android.view.View.GONE);

        WebSettings settings = webViewJitsi.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webViewJitsi.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {

                request.grant(request.getResources());
            }
        });

        webViewJitsi.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view,
                                                    WebResourceRequest request) {
                return false;
            }
        });

        String encodedName = Uri.encode("Dr. " + doctorName);
        String url = "https://meet.jit.si/" + roomName
                + "#userInfo.displayName=" + encodedName
                + "&config.prejoinPageEnabled=false"
                + "&config.startWithAudioMuted=false"
                + "&interfaceConfig.TOOLBAR_BUTTONS="
                + Uri.encode("[\"microphone\",\"camera\",\"hangup\",\"chat\"]");

        webViewJitsi.loadUrl(url);
    }



    @Override
    public void onBackPressed() {

        if (webViewJitsi != null
                && webViewJitsi.getVisibility() == android.view.View.VISIBLE) {
            webViewJitsi.setVisibility(android.view.View.GONE);
            findViewById(R.id.scrollContent).setVisibility(android.view.View.VISIBLE);
        } else if (webViewJitsi != null && webViewJitsi.canGoBack()) {
            webViewJitsi.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webViewJitsi != null) webViewJitsi.destroy();
        super.onDestroy();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}