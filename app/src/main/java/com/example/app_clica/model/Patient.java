package com.example.app_clica.model;

import com.google.firebase.firestore.Exclude;

public class Patient {
    @Exclude
    public String id;
    public String name;
    public String lastName;
    public String dni;
    public String phone;
    public String assignedDoctorId;

    // Required for Firebase
    public Patient() {}

    public Patient(String name, String lastName, String dni, String phone, String assignedDoctorId) {
        this.name = name;
        this.lastName = lastName;
        this.dni = dni;
        this.phone = phone;
        this.assignedDoctorId = assignedDoctorId;
    }
}