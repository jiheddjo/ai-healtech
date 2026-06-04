package com.example.healthcareapp;

public class DoctorItem {
    public final int id;
    public final String name;

    public DoctorItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}