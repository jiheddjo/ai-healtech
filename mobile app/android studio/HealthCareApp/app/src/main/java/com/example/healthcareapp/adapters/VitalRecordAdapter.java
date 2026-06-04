package com.example.healthcareapp.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.healthcareapp.R;
import com.example.healthcareapp.models.VitalRecord;

import java.util.List;

public class VitalRecordAdapter extends ArrayAdapter<VitalRecord> {

    public interface Listener {
        void onOpen(VitalRecord record);
    }

    private final Activity activity;
    private final Listener listener;

    public VitalRecordAdapter(Activity activity, List<VitalRecord> items, Listener listener) {
        super(activity, 0, items);
        this.activity = activity;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(activity).inflate(R.layout.row_doctor_history, parent, false);
        }

        VitalRecord r = getItem(position);
        if (r == null) return view;

        ((TextView) view.findViewById(R.id.tvPatientName)).setText(r.patientName);
        ((TextView) view.findViewById(R.id.tvDate)).setText(r.date);
        ((TextView) view.findViewById(R.id.tvBp)).setText("🩸 " + r.bp);
        ((TextView) view.findViewById(R.id.tvO2)).setText("💨 " + r.o2);
        ((TextView) view.findViewById(R.id.tvTemp)).setText("🌡️ " + r.temp);
        ((TextView) view.findViewById(R.id.tvHr)).setText("❤️ " + r.hr);

        Button btnOpen = view.findViewById(R.id.btnOpen);
        btnOpen.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpen(r);
            } else {
                Toast.makeText(activity, "Ouvrir: " + r.patientName, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}