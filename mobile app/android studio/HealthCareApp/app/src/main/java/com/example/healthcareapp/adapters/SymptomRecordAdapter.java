package com.example.healthcareapp.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.healthcareapp.R;
import com.example.healthcareapp.models.SymptomRecord;

import java.util.List;

public class SymptomRecordAdapter extends ArrayAdapter<SymptomRecord> {

    public interface Listener {
        void onDetails(SymptomRecord record);
    }

    private final Activity activity;
    private final List<SymptomRecord> items;
    private final Listener listener;

    public SymptomRecordAdapter(Activity activity, List<SymptomRecord> items, Listener listener) {
        super(activity, 0, items);
        this.activity = activity;
        this.items = items;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(activity).inflate(R.layout.row_doctor_symptom, parent, false);
        }

        SymptomRecord r = items.get(position);

        ((TextView) view.findViewById(R.id.tvPatientName)).setText(r.patientName);
        ((TextView) view.findViewById(R.id.tvDate)).setText(r.date);
        ((TextView) view.findViewById(R.id.tvSymptoms)).setText(r.symptoms);
        ((TextView) view.findViewById(R.id.tvSeverity)).setText("Gravité: " + r.severity);

        Button btnDetails = view.findViewById(R.id.btnDetails);
        btnDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDetails(r);
            } else {
                Toast.makeText(activity, "Détails: " + r.patientName, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}