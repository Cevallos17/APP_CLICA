package com.example.app_clica.model;

import com.google.firebase.firestore.Exclude;

public class Doctor {
    @Exclude
    public String id;
    public String name;
    public String lastName;
    public String specialty;
    public String licenseNumber;

    // Required for Firebase
    public Doctor() {}

    public Doctor(String name, String lastName, String specialty, String licenseNumber) {
        this.name = name;
        this.lastName = lastName;
        this.specialty = specialty;
        this.licenseNumber = licenseNumber;
    }

    @Override
    public String toString() {
        return name + " " + lastName + " (" + specialty + ")";
    }
}