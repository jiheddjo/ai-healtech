package com.example.healthcareapp.models;

public class DoctorAppointment {
    public final String id;
    public final String patientName;
    public final String time;
    public final String type;
    public final String status;

    public DoctorAppointment(String id, String patientName, String time, String type, String status) {
        this.id = id;
        this.patientName = patientName;
        this.time = time;
        this.type = type;
        this.status = status;
    }
}