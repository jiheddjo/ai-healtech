package com.example.healthcareapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PatientJoinMeetActivity extends AppCompatActivity {

    private TextView tvJitsiLink;
    private Button btnJoinWebView, btnJoinBrowser;
    private WebView webViewJitsi;
    private ImageButton btnBack;

    private int doctorId;
    private String appointmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_join_meet);

        tvJitsiLink = findViewById(R.id.tvJitsiLink);
        btnJoinWebView = findViewById(R.id.btnJoinWebView);
        btnJoinBrowser = findViewById(R.id.btnJoinBrowser);
        webViewJitsi = findViewById(R.id.webViewJitsi);
        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        doctorId = getIntent().getIntExtra("doctor_id", 0);
        appointmentId = getIntent().getStringExtra("appointment_id");
        if (appointmentId == null) appointmentId = "";
        appointmentId = appointmentId.trim();

        if (doctorId <= 0 || appointmentId.isEmpty()) {
            toast("Paramètres meet manquants");
            finish();
            return;
        }

        String roomName = "consult-doc" + doctorId + "-appt" + appointmentId;
        String jitsiUrl = "https://meet.jit.si/" + roomName;

        tvJitsiLink.setText(jitsiUrl);

        btnJoinBrowser.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(jitsiUrl));
            startActivity(i);
        });

        btnJoinWebView.setOnClickListener(v -> loadJitsiInWebView(roomName));
    }

    private void loadJitsiInWebView(String roomName) {
        webViewJitsi.setVisibility(android.view.View.VISIBLE);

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

        String url = "https://meet.jit.si/" + roomName
                + "#config.prejoinPageEnabled=false"
                + "&config.startWithAudioMuted=false";

        webViewJitsi.loadUrl(url);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}