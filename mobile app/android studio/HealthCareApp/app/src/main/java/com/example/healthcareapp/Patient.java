package com.example.healthcareapp;


import java.io.Serializable;

public class Patient implements Serializable {
    public String nationalId, firstName, secondName, email, password, gender, birthdate, weight, height, doctorId;
    public String firstEmergency, secondEmergency, bloodType, bloodPressure, pregnant, liver, diabetes;

    public Patient(String nationalId, String firstName, String secondName, String email, String password,
                   String gender, String birthdate, String weight, String height, String doctorId,
                   String firstEmergency, String secondEmergency, String bloodType, String bloodPressure,
                   String pregnant, String liver, String diabetes) {
        this.nationalId = nationalId;
        this.firstName = firstName;
        this.secondName = secondName;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.birthdate = birthdate;
        this.weight = weight;
        this.height = height;
        this.doctorId = doctorId;
        this.firstEmergency = firstEmergency;
        this.secondEmergency = secondEmergency;
        this.bloodType = bloodType;
        this.bloodPressure = bloodPressure;
        this.pregnant = pregnant;
        this.liver = liver;
        this.diabetes = diabetes;
    }

    public Patient() {}
}