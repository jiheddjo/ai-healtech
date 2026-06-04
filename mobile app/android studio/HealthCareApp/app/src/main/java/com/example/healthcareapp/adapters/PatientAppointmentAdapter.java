package com.example.healthcareapp.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.healthcareapp.R;
import com.example.healthcareapp.models.PatientAppointment;

import java.util.List;

public class PatientAppointmentAdapter extends BaseAdapter {

    private final Activity activity;
    private final List<PatientAppointment> items;
    private final LayoutInflater inflater;

    public PatientAppointmentAdapter(Activity activity, List<PatientAppointment> items) {
        this.activity = activity;
        this.items = items;
        this.inflater = LayoutInflater.from(activity);
    }

    @Override
    public int getCount() {
        return items == null ? 0 : items.size();
    }

    @Override
    public PatientAppointment getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.row_patient_appointment_pro, parent, false);
        }

        PatientAppointment item = getItem(position);

        TextView tvDoctorName = view.findViewById(R.id.tvDoctorName);
        TextView tvStatus = view.findViewById(R.id.tvStatus);
        TextView tvType = view.findViewById(R.id.tvType);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvTime = view.findViewById(R.id.tvTime);
        Button btnJoin = view.findViewById(R.id.btnJoin);

        tvDoctorName.setText(item.doctorName);
        tvStatus.setText(item.status);
        tvType.setText("Type: " + item.type);
        tvDate.setText(item.date);
        tvTime.setText(item.time);

        btnJoin.setEnabled(item.joinEnabled);
        btnJoin.setAlpha(item.joinEnabled ? 1f : 0.5f);

        btnJoin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item.joinEnabled) {
                    Toast.makeText(activity, "Rejoindre: " + item.doctorName, Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }
}