package com.example.healthcareapp.adapters;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.healthcareapp.R;
import com.example.healthcareapp.models.DoctorPatient;

import java.util.List;

public class DoctorPatientAdapter extends ArrayAdapter<DoctorPatient> {

    public interface Listener {
        void onOpenPatient(DoctorPatient patient);
    }

    private final Activity activity;
    private final List<DoctorPatient> items;
    private final Listener listener;

    public DoctorPatientAdapter(Activity activity, List<DoctorPatient> items, Listener listener) {
        super(activity, 0, items);
        this.activity = activity;
        this.items = items;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(activity).inflate(R.layout.row_doctor_patient, parent, false);
        }

        DoctorPatient p = items.get(position);

        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvId = view.findViewById(R.id.tvId);
        TextView tvInfo = view.findViewById(R.id.tvInfo);
        Button btnOpen = view.findViewById(R.id.btnOpen);
        Button btnCall = view.findViewById(R.id.btnCall);

        tvName.setText(p.name);
        tvId.setText(p.id);
        tvInfo.setText(" Groupe: " + p.bloodGroup);

        btnOpen.setOnClickListener(v -> {
            if (listener != null) listener.onOpenPatient(p);
        });

        btnCall.setOnClickListener(v -> {
            if (p.phone == null || p.phone.trim().isEmpty()) {
                Toast.makeText(activity, "Numéro introuvable", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + p.phone));
            activity.startActivity(intent);
        });

        return view;
    }
}