package com.example.healthcareapp;


import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class PatientAdminAdapter extends BaseAdapter {
    public interface PatientActionListener { void onEdit(Patient patient); void onDelete(Patient patient); }
    private final Context context;
    private final ArrayList<Patient> patients;
    private final PatientActionListener listener;

    public PatientAdminAdapter(Context context, ArrayList<Patient> patients, PatientActionListener listener) {
        this.context = context;
        this.patients = patients;
        this.listener = listener;
    }

    @Override public int getCount() { return patients.size(); }
    @Override public Object getItem(int i) { return patients.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if(convertView == null) convertView = LayoutInflater.from(context).inflate(R.layout.row_patient_admin, parent, false);

        Patient p = patients.get(position);
        ((TextView)convertView.findViewById(R.id.tvName)).setText(p.firstName+" "+p.secondName+" ("+p.nationalId+")");
        ((TextView)convertView.findViewById(R.id.tvDetails)).setText(
                "Mail:"+p.email+" | Docteur:"+p.doctorId+" | Naissance:"+p.birthdate);

        convertView.findViewById(R.id.btnEdit).setOnClickListener(v -> listener.onEdit(p));
        convertView.findViewById(R.id.btnDelete).setOnClickListener(v -> listener.onDelete(p));
        return convertView;
    }
}