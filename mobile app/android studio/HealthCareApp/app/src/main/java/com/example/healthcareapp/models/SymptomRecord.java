package com.example.healthcareapp.models;

public class SymptomRecord {
    public final String id;
    public final String patientName;
    public final String date;      // yyyy-MM-dd
    public final String symptoms;  // texte
    public final String severity;  // Légère / Modérée / Sévère

    public SymptomRecord(String id, String patientName, String date, String symptoms, String severity) {
        this.id = id;
        this.patientName = patientName;
        this.date = date;
        this.symptoms = symptoms;
        this.severity = severity;
    }
}