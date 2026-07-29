package com.example.app_clica;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_clica.model.Doctor;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DoctorActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private FirebaseFirestore db;
    private List<Doctor> doctorList;
    private DoctorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctors);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerViewDoctors);
        fabAdd = findViewById(R.id.fabAddDoctor);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        doctorList = new ArrayList<>();
        adapter = new DoctorAdapter(doctorList);
        recyclerView.setAdapter(adapter);

        loadDoctors();

        fabAdd.setOnClickListener(v -> showDoctorDialog(null));
    }

    private void loadDoctors() {
        db.collection("doctors").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                return;
            }
            doctorList.clear();
            if (value != null) {
                for (QueryDocumentSnapshot doc : value) {
                    Doctor doctor = doc.toObject(Doctor.class);
                    doctor.id = doc.getId();
                    doctorList.add(doctor);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showDoctorDialog(Doctor doctor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_doctor, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.etDoctorName);
        EditText etLastName = view.findViewById(R.id.etDoctorLastName);
        EditText etSpecialty = view.findViewById(R.id.etDoctorSpecialty);
        EditText etLicense = view.findViewById(R.id.etDoctorLicense);
        Button btnSave = view.findViewById(R.id.btnSaveDoctor);

        if (doctor != null) {
            etName.setText(doctor.name);
            etLastName.setText(doctor.lastName);
            etSpecialty.setText(doctor.specialty);
            etLicense.setText(doctor.licenseNumber);
        }

        AlertDialog dialog = builder.create();
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String lastName = etLastName.getText().toString();
            String specialty = etSpecialty.getText().toString();
            String license = etLicense.getText().toString();

            if (name.isEmpty() || lastName.isEmpty()) {
                Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (doctor == null) {
                db.collection("doctors").add(new Doctor(name, lastName, specialty, license));
            } else {
                doctor.name = name;
                doctor.lastName = lastName;
                doctor.specialty = specialty;
                doctor.licenseNumber = license;
                db.collection("doctors").document(doctor.id).set(doctor);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.ViewHolder> {
        private List<Doctor> list;

        public DoctorAdapter(List<Doctor> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_doctor, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Doctor d = list.get(position);
            holder.tvName.setText(d.name + " " + d.lastName);
            holder.tvSpecialty.setText(d.specialty);
            holder.tvLicense.setText("CMP: " + d.licenseNumber);
            holder.btnEdit.setOnClickListener(v -> showDoctorDialog(d));
            holder.btnDelete.setOnClickListener(v -> {
                db.collection("doctors").document(d.id).delete();
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvSpecialty, tvLicense;
            android.widget.ImageButton btnEdit, btnDelete;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvDoctorName);
                tvSpecialty = itemView.findViewById(R.id.tvDoctorSpecialty);
                tvLicense = itemView.findViewById(R.id.tvDoctorLicense);
                btnEdit = itemView.findViewById(R.id.btnEditDoctor);
                btnDelete = itemView.findViewById(R.id.btnDeleteDoctor);
            }
        }
    }
}