package com.example.healthcareapp.models;

public class DoctorPatient {
    public final String id;
    public final String name;
    public final int age;
    public final String bloodGroup;
    public final String phone;

    public DoctorPatient(String id, String name, int age, String bloodGroup, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
    }
}