package com.example.healthcareapp;

import java.io.Serializable;

public class Doctor implements Serializable {
    public String doctorId, fristName, secondName, email, password, medicalId, hospitalClinicId;
    public Doctor(String d, String f, String s, String e, String p, String m, String h) {
        doctorId=d; fristName=f; secondName=s; email=e; password=p; medicalId=m; hospitalClinicId=h;
    }
    public Doctor() {}
}
