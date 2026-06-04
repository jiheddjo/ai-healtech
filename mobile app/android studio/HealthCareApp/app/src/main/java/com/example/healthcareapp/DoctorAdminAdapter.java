package com.example.healthcareapp;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class DoctorAdminAdapter extends BaseAdapter {
    public interface DoctorActionListener { void onEdit(Doctor doctor); void onDelete(Doctor doctor); }
    private final Context context;
    private final ArrayList<Doctor> doctors;
    private final DoctorActionListener listener;

    public DoctorAdminAdapter(Context ctx, ArrayList<Doctor> list, DoctorActionListener l) {
        context = ctx; doctors = list; listener = l;
    }
    @Override public int getCount() { return doctors.size(); }
    @Override public Object getItem(int i) { return doctors.get(i); }
    @Override public long getItemId(int i) { return i; }
    @Override
    public View getView(int pos, View cv, ViewGroup g) {
        if(cv == null) cv = LayoutInflater.from(context).inflate(R.layout.row_doctor_admin, g, false);
        Doctor d = doctors.get(pos);
        ((TextView)cv.findViewById(R.id.tvName)).setText("Dr. "+d.fristName+" "+d.secondName+" ("+d.doctorId+")");
        ((TextView)cv.findViewById(R.id.tvDetails)).setText(
                "Email: "+d.email+" | Médical: "+d.medicalId+" | Hôpital: "+d.hospitalClinicId);
        cv.findViewById(R.id.btnEdit).setOnClickListener(v -> listener.onEdit(d));
        cv.findViewById(R.id.btnDelete).setOnClickListener(v -> listener.onDelete(d));
        return cv;
    }
}