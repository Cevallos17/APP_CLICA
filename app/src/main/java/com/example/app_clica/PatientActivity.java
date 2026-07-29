package com.example.app_clica;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_clica.model.Doctor;
import com.example.app_clica.model.Patient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PatientActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private FirebaseFirestore db;
    private List<Patient> patientList;
    private List<Doctor> doctorList;
    private PatientAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patients);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerViewPatients);
        fabAdd = findViewById(R.id.fabAddPatient);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        patientList = new ArrayList<>();
        doctorList = new ArrayList<>();
        adapter = new PatientAdapter(patientList);
        recyclerView.setAdapter(adapter);

        loadDoctors(); // Need doctors for the spinner and for the list
        loadPatients();

        fabAdd.setOnClickListener(v -> showPatientDialog(null));
    }

    private void loadDoctors() {
        db.collection("doctors").addSnapshotListener((value, error) -> {
            if (value != null) {
                doctorList.clear();
                for (QueryDocumentSnapshot doc : value) {
                    Doctor d = doc.toObject(Doctor.class);
                    d.id = doc.getId();
                    doctorList.add(d);
                }
                adapter.notifyDataSetChanged(); // To update doctor names in patient list
            }
        });
    }

    private void loadPatients() {
        db.collection("patients").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar pacientes", Toast.LENGTH_SHORT).show();
                return;
            }
            patientList.clear();
            if (value != null) {
                for (QueryDocumentSnapshot doc : value) {
                    Patient p = doc.toObject(Patient.class);
                    p.id = doc.getId();
                    patientList.add(p);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showPatientDialog(Patient patient) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_patient, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.etPatientName);
        EditText etLastName = view.findViewById(R.id.etPatientLastName);
        EditText etDni = view.findViewById(R.id.etPatientDni);
        EditText etPhone = view.findViewById(R.id.etPatientPhone);
        Spinner spinnerDoctors = view.findViewById(R.id.spinnerDoctors);
        Button btnSave = view.findViewById(R.id.btnSavePatient);

        ArrayAdapter<Doctor> doctorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, doctorList);
        doctorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDoctors.setAdapter(doctorAdapter);

        if (patient != null) {
            etName.setText(patient.name);
            etLastName.setText(patient.lastName);
            etDni.setText(patient.dni);
            etPhone.setText(patient.phone);
            for (int i = 0; i < doctorList.size(); i++) {
                if (doctorList.get(i).id.equals(patient.assignedDoctorId)) {
                    spinnerDoctors.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = builder.create();
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String lastName = etLastName.getText().toString();
            String dni = etDni.getText().toString();
            String phone = etPhone.getText().toString();
            Doctor selectedDoctor = (Doctor) spinnerDoctors.getSelectedItem();

            if (name.isEmpty() || lastName.isEmpty() || selectedDoctor == null) {
                Toast.makeText(this, "Complete los campos y asigne un doctor", Toast.LENGTH_SHORT).show();
                return;
            }

            if (patient == null) {
                db.collection("patients").add(new Patient(name, lastName, dni, phone, selectedDoctor.id));
            } else {
                patient.name = name;
                patient.lastName = lastName;
                patient.dni = dni;
                patient.phone = phone;
                patient.assignedDoctorId = selectedDoctor.id;
                db.collection("patients").document(patient.id).set(patient);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.ViewHolder> {
        private List<Patient> list;

        public PatientAdapter(List<Patient> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Patient p = list.get(position);
            holder.tvName.setText(p.name + " " + p.lastName);
            holder.tvDni.setText("DNI: " + p.dni);
            
            String doctorName = "No asignado";
            for (Doctor d : doctorList) {
                if (d.id.equals(p.assignedDoctorId)) {
                    doctorName = d.name + " " + d.lastName;
                    break;
                }
            }
            holder.tvDoctor.setText("Atendido por: " + doctorName);

            holder.btnEdit.setOnClickListener(v -> showPatientDialog(p));
            holder.btnDelete.setOnClickListener(v -> {
                db.collection("patients").document(p.id).delete();
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDni, tvDoctor;
            android.widget.ImageButton btnEdit, btnDelete;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvPatientName);
                tvDni = itemView.findViewById(R.id.tvPatientDni);
                tvDoctor = itemView.findViewById(R.id.tvAssignedDoctor);
                btnEdit = itemView.findViewById(R.id.btnEditPatient);
                btnDelete = itemView.findViewById(R.id.btnDeletePatient);
            }
        }
    }
}