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
import com.example.healthcareapp.models.DoctorAppointment;

import java.util.List;

public class DoctorAppointmentAdapter extends ArrayAdapter<DoctorAppointment> {

    public interface Listener {
        void onOpenAppointment(DoctorAppointment appointment);
    }

    private final Activity activity;
    private final List<DoctorAppointment> items;
    private final Listener listener;

    public DoctorAppointmentAdapter(Activity activity, List<DoctorAppointment> items, Listener listener) {
        super(activity, 0, items);
        this.activity = activity;
        this.items = items;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(activity).inflate(R.layout.row_doctor_appointment, parent, false);
        }

        DoctorAppointment a = items.get(position);

        TextView tvPatientName = view.findViewById(R.id.tvPatientName);
        TextView tvTime = view.findViewById(R.id.tvTime);
        TextView tvType = view.findViewById(R.id.tvType);
        TextView tvStatus = view.findViewById(R.id.tvStatus);
        Button btnOpen = view.findViewById(R.id.btnOpen);

        tvPatientName.setText(a.patientName);
        tvTime.setText(a.time);
        tvType.setText(a.type);
        tvStatus.setText(a.status);

        btnOpen.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpenAppointment(a);
            } else {
                Toast.makeText(activity, "RDV: " + a.patientName, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}