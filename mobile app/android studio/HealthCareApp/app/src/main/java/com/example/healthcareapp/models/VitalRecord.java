package com.example.healthcareapp.models;

public class VitalRecord {
    public final String id;
    public final String patientName;
    public final String date;   // format: yyyy-MM-dd
    public final String bp;     // ex: 120/80
    public final String o2;     // ex: 98%
    public final String temp;   // ex: 36.7°C
    public final String hr;

    public String patientId;

    public VitalRecord(String id, String patientName, String date, String bp, String o2, String temp, String hr) {
        this.id = id;
        this.patientName = patientName;
        this.date = date;
        this.bp = bp;
        this.o2 = o2;
        this.temp = temp;
        this.hr = hr;
    }
}