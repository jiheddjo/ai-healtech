package com.example.healthcareapp.models;

public class PatientAppointment {
    public String doctorName;
    public String date;
    public String time;
    public String type;
    public String status;
    public boolean joinEnabled;

    public PatientAppointment(String doctorName, String date, String time, String type, String status, boolean joinEnabled) {
        this.doctorName = doctorName;
        this.date = date;
        this.time = time;
        this.type = type;
        this.status = status;
        this.joinEnabled = joinEnabled;
    }
}