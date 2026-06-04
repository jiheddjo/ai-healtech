package com.example.healthcareapp; // change selon ton package

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorVideoActivity extends AppCompatActivity {

    private TextView tvCallStatus;

    private Button btnStart;
    private Button btnEnd;
    private Button btnMic;
    private Button btnCamera;
    private Button btnSwitch;

    private boolean inCall = false;
    private boolean micEnabled = true;
    private boolean cameraEnabled = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_video);

        tvCallStatus = findViewById(R.id.tvCallStatus);

        btnStart = findViewById(R.id.btnStart);
        btnEnd = findViewById(R.id.btnEnd);
        btnMic = findViewById(R.id.btnMic);
        btnCamera = findViewById(R.id.btnCamera);
        btnSwitch = findViewById(R.id.btnSwitch);

        updateUi();

        btnStart.setOnClickListener(v -> startCall());
        btnEnd.setOnClickListener(v -> endCall());

        btnMic.setOnClickListener(v -> toggleMic());
        btnCamera.setOnClickListener(v -> toggleCamera());

        btnSwitch.setOnClickListener(v -> {
            if (!inCall) {
                Toast.makeText(this, "Démarre l'appel d'abord", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Switch caméra (simulation)", Toast.LENGTH_SHORT).show();
        });
    }

    private void startCall() {
        if (inCall) return;
        inCall = true;
        tvCallStatus.setText("Statut: en appel...");
        Toast.makeText(this, "Appel démarré (simulation)", Toast.LENGTH_SHORT).show();
        updateUi();
    }

    private void endCall() {
        if (!inCall) {
            finish();
            return;
        }
        inCall = false;
        tvCallStatus.setText("Statut: terminé");
        Toast.makeText(this, "Appel terminé (simulation)", Toast.LENGTH_SHORT).show();
        updateUi();


    }

    private void toggleMic() {
        if (!inCall) {
            Toast.makeText(this, "Démarre l'appel d'abord", Toast.LENGTH_SHORT).show();
            return;
        }
        micEnabled = !micEnabled;
        Toast.makeText(this, micEnabled ? "Micro ON" : "Micro OFF", Toast.LENGTH_SHORT).show();
        updateUi();
    }

    private void toggleCamera() {
        if (!inCall) {
            Toast.makeText(this, "Démarre l'appel d'abord", Toast.LENGTH_SHORT).show();
            return;
        }
        cameraEnabled = !cameraEnabled;
        Toast.makeText(this, cameraEnabled ? "Caméra ON" : "Caméra OFF", Toast.LENGTH_SHORT).show();
        updateUi();
    }

    private void updateUi() {

        btnMic.setEnabled(inCall);
        btnCamera.setEnabled(inCall);
        btnSwitch.setEnabled(inCall);

        btnStart.setEnabled(!inCall);


        btnMic.setText(micEnabled ? "Micro" : "Micro (OFF)");
        btnCamera.setText(cameraEnabled ? "Caméra" : "Caméra (OFF)");


        btnEnd.setVisibility(View.VISIBLE);
    }
}