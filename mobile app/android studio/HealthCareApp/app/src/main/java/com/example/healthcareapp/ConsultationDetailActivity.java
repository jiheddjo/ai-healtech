package com.example.healthcareapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ConsultationDetailActivity extends AppCompatActivity {

    private ImageButton btnBack;

    private WebView webViewJitsi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultation_detail);


        int appointmentId  = getIntent().getIntExtra("appointment_id", 0);
        String doctorName  = getIntent().getStringExtra("doctor_name");
        String date        = getIntent().getStringExtra("date");
        String time        = getIntent().getStringExtra("time");
        int doctorId       = getIntent().getIntExtra("doctor_id", 0);
        boolean isPast     = getIntent().getBooleanExtra("is_past", false);


        ((TextView) findViewById(R.id.tvDetailDoctor))
                .setText("Dr. " + doctorName);
        ((TextView) findViewById(R.id.tvDetailDate))
                .setText("📅 " + date);
        ((TextView) findViewById(R.id.tvDetailTime))
                .setText("🕐 " + time);
        ((TextView) findViewById(R.id.tvDetailStatus))
                .setText(isPast ? "Statut : Passé" : "Statut : À venir");


        String roomName = "consult-doc" + doctorId + "-appt" + appointmentId;
        String jitsiUrl = "https://meet.jit.si/" + roomName;


        TextView tvLink = findViewById(R.id.tvJitsiLink);
        tvLink.setText(jitsiUrl);

        webViewJitsi = findViewById(R.id.webViewJitsi);


        Button btnJoinWebView = findViewById(R.id.btnJoinWebView);
        btnJoinWebView.setEnabled(!isPast);
        btnJoinWebView.setAlpha(isPast ? 0.5f : 1f);
        btnJoinWebView.setOnClickListener(v -> loadJitsiInWebView(roomName));


        Button btnJoinBrowser = findViewById(R.id.btnJoinBrowser);
        btnJoinBrowser.setEnabled(!isPast);
        btnJoinBrowser.setAlpha(isPast ? 0.5f : 1f);
        btnJoinBrowser.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(jitsiUrl));
            startActivity(intent);
        });


        btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadJitsiInWebView(String roomName) {
        String patientName = getSharedPreferences("session", MODE_PRIVATE)
                .getString("first_name", "Patient");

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

        webViewJitsi.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view,
                                                    android.webkit.WebResourceRequest request) {
                return false;
            }
        });

        String encodedName = Uri.encode(patientName);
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
                && webViewJitsi.getVisibility() == android.view.View.VISIBLE
                && webViewJitsi.canGoBack()) {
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
}